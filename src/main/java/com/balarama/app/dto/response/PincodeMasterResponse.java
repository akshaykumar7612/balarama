package com.balarama.app.dto.response;

import java.util.Set;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PincodeMasterResponse {
    private Long id;
    private String pincode;
    private String district;
    private String state;
    private Set<String> areas;
}
