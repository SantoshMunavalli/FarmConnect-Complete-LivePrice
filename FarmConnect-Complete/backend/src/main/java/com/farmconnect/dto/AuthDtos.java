package com.farmconnect.dto;

import com.farmconnect.entity.Role;
import jakarta.validation.constraints.*;

public final class AuthDtos {
    private AuthDtos() {}
    public record RegisterRequest(@NotBlank @Size(max=120) String fullName,
      @NotBlank @Pattern(regexp="^[0-9]{10}$",message="Mobile must contain 10 digits") String mobile,
      @NotBlank @Size(min=8,max=72) String password, @NotNull Role role) {}
    public record LoginRequest(@NotBlank @Pattern(regexp="^[0-9]{10}$") String mobile,@NotBlank String password) {}
    public record AuthResponse(String token, Long id, String fullName, String mobile, Role role) {}
}