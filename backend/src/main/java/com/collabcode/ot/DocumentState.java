package com.collabcode.ot;

import lombok.*;

import java.io.Serializable;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DocumentState implements Serializable {

    private String fileId;
    private String content;
    private long revision;

    // Recent operations kept for server-side OT transform against lagged clients.
    // Trimmed to last MAX_OPS entries after each apply.
    public static final int MAX_OPS = 200;
}
