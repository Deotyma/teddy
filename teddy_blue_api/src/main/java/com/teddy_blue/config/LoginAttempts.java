package com.teddy_blue.config;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

import org.springframework.stereotype.Component;

/**
 * Freine la recherche de mots de passe. Deux compteurs par e-mail : un par
 * adresse IP, strict, et un pour toutes les adresses, plus large, pour qu'un
 * inconnu ne puisse pas facilement bloquer le compte d'un membre.
 * Les compteurs sont en memoire : ils repartent de zero au redemarrage.
 */
@Component
public class LoginAttempts {

    static final int MAX_PER_ADDRESS = 5;
    static final int MAX_PER_EMAIL = 50;
    static final Duration WINDOW = Duration.ofMinutes(15);
    private static final int MAX_ENTRIES = 20_000;

    private record Failures(int count, Instant end) {
    }

    private final Clock clock;
    private final int maxPerAddress;
    private final int maxPerEmail;
    private final Map<String, Failures> failures = new LinkedHashMap<>() {
	private static final long serialVersionUID = 1L;

	@Override
	protected boolean removeEldestEntry(Map.Entry<String, Failures> eldest) {
	    return size() > MAX_ENTRIES;
	}
    };

    public LoginAttempts() {
	this(Clock.systemUTC());
    }

    LoginAttempts(Clock clock) {
	this(clock, MAX_PER_ADDRESS, MAX_PER_EMAIL);
    }

    LoginAttempts(Clock clock, int maxPerAddress, int maxPerEmail) {
	this.clock = clock;
	this.maxPerAddress = maxPerAddress;
	this.maxPerEmail = maxPerEmail;
    }

    /** Refuse l'essai si la limite est atteinte, meme avec le bon mot de passe. */
    public synchronized void check(String email, String address) {
	Instant now = clock.instant();
	Instant end = later(blockedUntil(pairKey(email, address), maxPerAddress, now),
		blockedUntil(emailKey(email), maxPerEmail, now));
	if (end != null) {
	    throw new TooManyAttemptsException(Duration.between(now, end));
	}
    }

    public synchronized void failed(String email, String address) {
	increment(pairKey(email, address));
	increment(emailKey(email));
    }

    public synchronized void succeeded(String email, String address) {
	failures.remove(pairKey(email, address));
    }

    /** Le mot de passe vient d'etre change : le membre peut se connecter tout de suite. */
    public synchronized void forget(String email, String address) {
	failures.remove(pairKey(email, address));
	failures.remove(emailKey(email));
    }

    private void increment(String key) {
	Instant now = clock.instant();
	failures.compute(key, (k, old) -> (old == null) || !now.isBefore(old.end())
		? new Failures(1, now.plus(WINDOW))
		: new Failures(old.count() + 1, old.end()));
    }

    private Instant blockedUntil(String key, int max, Instant now) {
	Failures current = failures.get(key);
	return (current != null) && (current.count() >= max) && now.isBefore(current.end()) ? current.end() : null;
    }

    private static Instant later(Instant a, Instant b) {
	if ((a == null) || (b == null)) {
	    return a == null ? b : a;
	}
	return a.isAfter(b) ? a : b;
    }

    private static String emailKey(String email) {
	return email == null ? "" : email.strip().toLowerCase(Locale.ROOT);
    }

    private static String pairKey(String email, String address) {
	return emailKey(email) + "\n" + address;
    }
}
