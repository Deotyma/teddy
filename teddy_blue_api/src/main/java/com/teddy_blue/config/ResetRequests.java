package com.teddy_blue.config;

import java.time.Clock;

import org.springframework.stereotype.Component;

/**
 * Limite les demandes de "mot de passe oublie", pour que personne ne puisse
 * remplir la boite d'un membre ni epuiser les envois d'e-mails du site.
 * La limite est la meme que le compte existe ou non.
 */
@Component
public class ResetRequests {

    static final int MAX_PER_EMAIL_AND_ADDRESS = 3;
    static final int MAX_PER_EMAIL = 6;
    static final int MAX_PER_ADDRESS = 20;

    private final LoginAttempts byEmail = new LoginAttempts(Clock.systemUTC(), MAX_PER_EMAIL_AND_ADDRESS, MAX_PER_EMAIL);
    private final LoginAttempts byAddress = new LoginAttempts(Clock.systemUTC(), MAX_PER_ADDRESS, Integer.MAX_VALUE);

    /** Compte la demande, ou la refuse si la limite est atteinte. */
    public synchronized void count(String email, String address) {
	byEmail.check(email, address);
	byAddress.check("", address);
	byEmail.failed(email, address);
	byAddress.failed("", address);
    }
}
