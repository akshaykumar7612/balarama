package com.balarama.app.dto.request;

import lombok.Data;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.Set;

@Data
public class UpdateUserRequest {

    @NotBlank
    private String username;

    @Size(max = 50)
    @Email
    private String email;

    private String fullName;

    @Size(min = 10, max = 10)
    private String mobile;

    // Optional — only updated if provided
    @Size(min = 6, max = 40)
    private String password;

    private Set<String> roles;
}
