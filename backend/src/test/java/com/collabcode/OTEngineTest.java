package com.collabcode;

import com.collabcode.ot.OTEngine;
import com.collabcode.ot.OTOperation;
import com.collabcode.ot.OTOperationType;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class OTEngineTest {

    private OTOperation insert(int pos, String text, String clientId) {
        return OTOperation.builder()
                .type(OTOperationType.INSERT)
                .position(pos).content(text).clientId(clientId).revision(0).build();
    }

    private OTOperation delete(int pos, int len, String clientId) {
        return OTOperation.builder()
                .type(OTOperationType.DELETE)
                .position(pos).length(len).clientId(clientId).revision(0).build();
    }

    // ---- apply ----

    @Test
    void applyInsert() {
        assertThat(OTEngine.apply("hello", insert(5, " world", "c1"))).isEqualTo("hello world");
        assertThat(OTEngine.apply("hello", insert(0, "say ", "c1"))).isEqualTo("say hello");
    }

    @Test
    void applyDelete() {
        assertThat(OTEngine.apply("hello world", delete(5, 6, "c1"))).isEqualTo("hello");
        assertThat(OTEngine.apply("hello", delete(0, 5, "c1"))).isEqualTo("");
    }

    // ---- INSERT vs INSERT ----

    @Test
    void insertBeforeInsert_noShift() {
        // op1 at 0, op2 at 5 — op1 should be unchanged
        OTOperation op1 = insert(0, "AB", "c1");
        OTOperation op2 = insert(5, "XY", "c2");
        assertThat(OTEngine.transform(op1, op2).getPosition()).isEqualTo(0);
    }

    @Test
    void insertAfterInsert_shifts() {
        OTOperation op1 = insert(5, "AB", "c1");
        OTOperation op2 = insert(3, "XY", "c2");
        assertThat(OTEngine.transform(op1, op2).getPosition()).isEqualTo(7); // 5 + len("XY")
    }

    @Test
    void samePositionInsert_tieBraking() {
        String doc = "hello";
        OTOperation op1 = insert(3, "A", "c1"); // c1 < c2 → c1 wins (goes first, no shift)
        OTOperation op2 = insert(3, "B", "c2");

        // Both applied to same doc at same position
        String afterOp1 = OTEngine.apply(doc, op1);     // "helAlo"
        OTOperation op2Prime = OTEngine.transform(op2, op1);
        String converged1 = OTEngine.apply(afterOp1, op2Prime);

        String afterOp2 = OTEngine.apply(doc, op2);
        OTOperation op1Prime = OTEngine.transform(op1, op2);
        String converged2 = OTEngine.apply(afterOp2, op1Prime);

        assertThat(converged1).isEqualTo(converged2); // convergence property
    }

    // ---- INSERT vs DELETE ----

    @Test
    void insertBeforeDelete_noShift() {
        OTOperation op1 = insert(1, "X", "c1");
        OTOperation op2 = delete(3, 2, "c2");
        assertThat(OTEngine.transform(op1, op2).getPosition()).isEqualTo(1);
    }

    @Test
    void insertAfterDelete_shiftsLeft() {
        OTOperation op1 = insert(7, "X", "c1");
        OTOperation op2 = delete(2, 3, "c2"); // deletes positions 2-4
        assertThat(OTEngine.transform(op1, op2).getPosition()).isEqualTo(4); // 7 - 3
    }

    @Test
    void insertInsideDeletedRegion_clamped() {
        OTOperation op1 = insert(3, "X", "c1");
        OTOperation op2 = delete(2, 4, "c2"); // deletes 2-5, op1 at 3 is inside
        assertThat(OTEngine.transform(op1, op2).getPosition()).isEqualTo(2); // clamped to delete start
    }

    // ---- DELETE vs DELETE ----

    @Test
    void deleteDeleteNoOverlap_afterSecond() {
        OTOperation op1 = delete(6, 2, "c1");
        OTOperation op2 = delete(1, 3, "c2"); // before op1
        OTOperation result = OTEngine.transform(op1, op2);
        assertThat(result.isNoop()).isFalse();
        assertThat(result.getPosition()).isEqualTo(3); // 6 - 3
        assertThat(result.getLength()).isEqualTo(2);
    }

    @Test
    void deleteDeleteFullOverlap_becomesNoop() {
        OTOperation op1 = delete(2, 3, "c1"); // positions 2-4
        OTOperation op2 = delete(1, 5, "c2"); // fully contains op1
        OTOperation result = OTEngine.transform(op1, op2);
        assertThat(result.isNoop()).isTrue();
    }

    // ---- Convergence smoke test ----

    @Test
    void convergence_insertAndDelete() {
        String doc = "hello world";
        OTOperation op1 = insert(5, "!!", "c1");
        OTOperation op2 = delete(6, 5, "c2"); // deletes "world"

        String path1 = OTEngine.apply(OTEngine.apply(doc, op1), OTEngine.transform(op2, op1));
        String path2 = OTEngine.apply(OTEngine.apply(doc, op2), OTEngine.transform(op1, op2));

        assertThat(path1).isEqualTo(path2);
    }
}
