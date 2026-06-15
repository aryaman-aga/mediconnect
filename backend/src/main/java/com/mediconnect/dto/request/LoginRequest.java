package com.mediconnect.dto.request;

import com.mediconnect.model.Role;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class LoginRequest {
    @Schema(example = "patient@mediconnect.com")
    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @Schema(example = "password123", format = "password")
    @NotBlank(message = "Password is required")
    private String password;

    @Schema(example = "PATIENT", allowableValues = {"PATIENT", "DOCTOR"})
    @NotNull(message = "Role is required")
    private Role role;

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
}
