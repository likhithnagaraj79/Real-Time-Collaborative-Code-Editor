package com.collabcode.dto;

import com.collabcode.model.RoomVisibility;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RoomRequest {

    @NotBlank
    @Size(min = 2, max = 80)
    private String name;

    @Size(max = 300)
    private String description;

    private RoomVisibility visibility = RoomVisibility.PRIVATE;

    private String defaultLanguage = "javascript";
}
