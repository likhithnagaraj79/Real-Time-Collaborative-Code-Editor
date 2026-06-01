package com.collabcode.ot;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.*;

@Getter
@Builder(toBuilder = true)
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class OTOperation {

    private String fileId;
    private OTOperationType type;
    private int position;
    private String content;   // populated for INSERT
    private int length;       // populated for DELETE
    private long revision;    // client revision at time of creation
    private String clientId;  // tie-breaking identifier
    private boolean noop;     // marks a cancelled/absorbed operation

    public OTOperation withPosition(int newPosition) {
        return toBuilder().position(newPosition).build();
    }

    public OTOperation withLength(int newLength) {
        return toBuilder().length(newLength).build();
    }

    public static OTOperation noopFrom(OTOperation op) {
        return op.toBuilder().noop(true).build();
    }

    public int insertLen() {
        return content == null ? 0 : content.length();
    }
}
