package com.teddy_blue.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Champs du profil modifiables. L'e-mail et le mot de passe n'en font pas partie. */
public record UserUpdate(@NotBlank @Size(max = 100) String firstName, @NotBlank @Size(max = 100) String lastName,
	@NotBlank @Size(max = 50) String nickName) {
}
