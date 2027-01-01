package com.teddy_blue.config;

import java.time.Duration;

/** Trop d'essais de connexion : il faut attendre. */
public class TooManyAttemptsException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final Duration wait;

    public TooManyAttemptsException(Duration wait) {
	this.wait = wait;
    }

    public Duration getWait() {
	return wait;
    }
}
