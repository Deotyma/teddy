package com.teddy_blue.config;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.teddy_blue.Services.CommuneDirectoryException;
import com.teddy_blue.Services.InvalidImageException;
import com.teddy_blue.Services.InvalidResetLinkException;
import com.teddy_blue.Services.MailNotConfiguredException;
import com.teddy_blue.Services.UnknownSkillException;

import jakarta.persistence.EntityNotFoundException;

/** Traduit les erreurs en reponses claires, sans detail technique. */
@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(AuthenticationException.class)
    ProblemDetail badCredentials(AuthenticationException ex) {
	return ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, "E-mail ou mot de passe incorrect.");
    }

    @ExceptionHandler(TooManyAttemptsException.class)
    ResponseEntity<ProblemDetail> tooManyAttempts(TooManyAttemptsException ex) {
	return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
		.header(HttpHeaders.RETRY_AFTER, String.valueOf(ex.getWait().toSeconds() + 1))
		.body(ProblemDetail.forStatusAndDetail(HttpStatus.TOO_MANY_REQUESTS,
			"Trop d'essais. Reessayez plus tard."));
    }

    @ExceptionHandler(EntityNotFoundException.class)
    ProblemDetail notFound(EntityNotFoundException ex) {
	return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, "Element introuvable.");
    }

    @ExceptionHandler(InvalidImageException.class)
    ProblemDetail invalidImage(InvalidImageException ex) {
	return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Le fichier n'est pas une image valide.");
    }

    @ExceptionHandler(UnknownSkillException.class)
    ProblemDetail unknownSkill(UnknownSkillException ex) {
	return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Une competence choisie n'existe pas.");
    }

    @ExceptionHandler(InvalidResetLinkException.class)
    ProblemDetail invalidResetLink(InvalidResetLinkException ex) {
	return ProblemDetail.forStatusAndDetail(HttpStatus.GONE, "Ce lien a expire ou a deja servi.");
    }

    @ExceptionHandler(MailNotConfiguredException.class)
    ProblemDetail mailNotConfigured(MailNotConfiguredException ex) {
	return ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE, "L'envoi d'e-mails ne marche pas pour le moment.");
    }

    @ExceptionHandler(CommuneDirectoryException.class)
    ProblemDetail directoryDown(CommuneDirectoryException ex) {
	return ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE, "La ville ne peut pas etre verifiee pour le moment.");
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ProblemDetail conflict(DataIntegrityViolationException ex) {
	return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "E-mail ou pseudo deja utilise.");
    }
}
