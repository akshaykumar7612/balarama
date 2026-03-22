package com.balarama.app.dto.request;

import java.util.Set;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class PincodeMasterRequest {
    @NotBlank
    private String pincode;

    @NotBlank
    private String district;

    @NotBlank
    private String state;

    @NotEmpty
    private Set<@NotBlank String> areas;
}
