package com.collabcode.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FileRequest {

    @NotBlank
    @Size(min = 1, max = 120)
    private String name;

    private String language = "javascript";

    private String content = "";
}
