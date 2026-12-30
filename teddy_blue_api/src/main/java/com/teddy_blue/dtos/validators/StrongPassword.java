package com.teddy_blue.dtos.validators;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

/** Memes regles que le formulaire d'inscription du site. */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
@Documented
@Constraint(validatedBy = StrongPasswordValidator.class)
public @interface StrongPassword {

    String message() default "8 caracteres minimum, avec majuscule, minuscule, chiffre et symbole";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
