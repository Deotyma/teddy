package com.teddy_blue.dtos;

import com.teddy_blue.dtos.validators.StrongPassword;

import jakarta.validation.constraints.NotNull;

public record ResetPasswordRequest(@NotNull String token, @NotNull @StrongPassword String password) {
}
