package com.teddy_blue.dtos.validators;

import java.nio.charset.StandardCharsets;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class StrongPasswordValidator implements ConstraintValidator<StrongPassword, String> {

    private static final int MIN_LENGTH = 8;
    /** Limite de l'algorithme BCrypt, en octets. */
    private static final int MAX_BYTES = 72;

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
	if (value == null) {
	    return true;
	}
	return (value.length() >= MIN_LENGTH)
		&& (value.getBytes(StandardCharsets.UTF_8).length <= MAX_BYTES)
		&& value.chars().anyMatch(Character::isUpperCase)
		&& value.chars().anyMatch(Character::isLowerCase)
		&& value.chars().anyMatch(Character::isDigit)
		&& value.chars().anyMatch(c -> !Character.isLetterOrDigit(c));
    }
}
