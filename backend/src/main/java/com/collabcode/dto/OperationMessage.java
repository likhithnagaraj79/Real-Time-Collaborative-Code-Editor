package com.collabcode.dto;

import com.collabcode.ot.OTOperationType;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class OperationMessage {

    private String fileId;
    private OTOperationType type;
    private int position;
    private String content;    // for INSERT
    private int length;        // for DELETE
    private long revision;     // client's document revision when op was created
    private String clientId;   // stable per-tab ID for OT tie-breaking
    private UUID userId;       // set by server
    private String username;   // set by server
    private long serverRevision; // set by server after applying
}
