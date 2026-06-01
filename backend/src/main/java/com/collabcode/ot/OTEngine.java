package com.collabcode.ot;

import java.util.List;

/**
 * Operational Transformation engine for collaborative text editing.
 *
 * Invariant: apply(apply(doc, op2), transform(op1, op2))
 *         == apply(apply(doc, op1), transform(op2, op1))
 */
public class OTEngine {

    /**
     * Transform op1 so it can be applied after op2 has already been applied.
     */
    public static OTOperation transform(OTOperation op1, OTOperation op2) {
        if (op1.isNoop() || op2.isNoop()) {
            return op1;
        }
        return switch (op1.getType()) {
            case INSERT -> switch (op2.getType()) {
                case INSERT -> transformInsertInsert(op1, op2);
                case DELETE -> transformInsertDelete(op1, op2);
            };
            case DELETE -> switch (op2.getType()) {
                case INSERT -> transformDeleteInsert(op1, op2);
                case DELETE -> transformDeleteDelete(op1, op2);
            };
        };
    }

    /**
     * Transform op1 against a sequence of concurrent operations, in order.
     */
    public static OTOperation transformAgainst(OTOperation op1, List<OTOperation> concurrentOps) {
        OTOperation current = op1;
        for (OTOperation concurrent : concurrentOps) {
            current = transform(current, concurrent);
            if (current.isNoop()) {
                return current;
            }
        }
        return current;
    }

    /**
     * Apply an operation to a document string, returning the new content.
     */
    public static String apply(String content, OTOperation op) {
        if (op.isNoop()) {
            return content;
        }
        int len = content.length();
        int pos = Math.max(0, Math.min(op.getPosition(), len));

        return switch (op.getType()) {
            case INSERT -> content.substring(0, pos) + op.getContent() + content.substring(pos);
            case DELETE -> {
                int end = Math.min(pos + op.getLength(), len);
                yield content.substring(0, pos) + content.substring(end);
            }
        };
    }

    // --- INSERT vs INSERT ---

    private static OTOperation transformInsertInsert(OTOperation op1, OTOperation op2) {
        if (op1.getPosition() < op2.getPosition()) {
            return op1;
        }
        if (op1.getPosition() > op2.getPosition()) {
            return op1.withPosition(op1.getPosition() + op2.insertLen());
        }
        // Same position: lower clientId goes first (lexicographic tie-break)
        if (op1.getClientId().compareTo(op2.getClientId()) <= 0) {
            return op1;
        }
        return op1.withPosition(op1.getPosition() + op2.insertLen());
    }

    // --- INSERT vs DELETE ---

    private static OTOperation transformInsertDelete(OTOperation op1, OTOperation op2) {
        int delEnd = op2.getPosition() + op2.getLength();
        if (op1.getPosition() <= op2.getPosition()) {
            return op1; // insert is before or at delete start
        }
        if (op1.getPosition() >= delEnd) {
            return op1.withPosition(op1.getPosition() - op2.getLength()); // insert is after deleted region
        }
        // Insert is inside the deleted region — clamp to start of deleted range
        return op1.withPosition(op2.getPosition());
    }

    // --- DELETE vs INSERT ---

    private static OTOperation transformDeleteInsert(OTOperation op1, OTOperation op2) {
        int delEnd = op1.getPosition() + op1.getLength();
        if (op2.getPosition() >= delEnd) {
            return op1; // insert is after delete region
        }
        if (op2.getPosition() <= op1.getPosition()) {
            return op1.withPosition(op1.getPosition() + op2.insertLen()); // insert shifts delete right
        }
        // Insert landed inside the deleted region — expand delete to consume it
        return op1.withLength(op1.getLength() + op2.insertLen());
    }

    // --- DELETE vs DELETE ---

    private static OTOperation transformDeleteDelete(OTOperation op1, OTOperation op2) {
        int op1End = op1.getPosition() + op1.getLength();
        int op2End = op2.getPosition() + op2.getLength();

        if (op2.getPosition() >= op1End) {
            // op2 is entirely after op1 — no adjustment needed
            return op1;
        }
        if (op2End <= op1.getPosition()) {
            // op2 is entirely before op1 — shift op1 left
            return op1.withPosition(op1.getPosition() - op2.getLength());
        }

        // Overlapping deletes — compute the residual range of op1 not covered by op2
        int overlapStart = Math.max(op1.getPosition(), op2.getPosition());
        int overlapEnd   = Math.min(op1End, op2End);
        int overlap      = overlapEnd - overlapStart;
        int newLen       = op1.getLength() - overlap;

        if (newLen <= 0) {
            return OTOperation.noopFrom(op1); // op1 was fully consumed by op2
        }

        // The surviving delete starts at the lesser of the two positions, adjusted
        int newPos = op1.getPosition() < op2.getPosition()
                ? op1.getPosition()
                : Math.max(0, op1.getPosition() - op2.getLength());

        return op1.withPosition(newPos).withLength(newLen);
    }
}
