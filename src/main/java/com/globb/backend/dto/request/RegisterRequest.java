package com.globb.backend.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RegisterRequest {

    @NotBlank(message = "Username, email and password are required.")
    private String username;

    @NotBlank(message = "Username, email and password are required.")
    @Email(message = "Please enter a valid email address.")
    private String email;

    private String phone;

    @NotBlank(message = "Username, email and password are required.")
    @Size(min = 6, message = "Password must be at least 6 characters.")
    private String password;
}
