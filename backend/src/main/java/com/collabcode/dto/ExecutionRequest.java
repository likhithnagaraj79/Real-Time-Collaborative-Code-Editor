package com.collabcode.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ExecutionRequest {

    @NotBlank
    private String language;

    @NotBlank
    @Size(max = 65_536)
    private String code;
}
