package com.teddy_blue.config;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;

class LoginAttemptsTests {

    private Instant now = Instant.parse("2027-01-01T10:00:00Z");

    private final LoginAttempts attempts = new LoginAttempts(new Clock() {
	@Override
	public Instant instant() {
	    return now;
	}

	@Override
	public ZoneId getZone() {
	    return ZoneOffset.UTC;
	}

	@Override
	public Clock withZone(ZoneId zone) {
	    return this;
	}
    });

    private void fail(int times, String email, String address) {
	for (int i = 0; i < times; i++) {
	    attempts.failed(email, address);
	}
    }

    @Test
    void blocksThenLetsInAfterTheWindow() {
	fail(LoginAttempts.MAX_PER_ADDRESS, "a@test.invalid", "1");
	assertThrows(TooManyAttemptsException.class, () -> attempts.check("A@test.invalid ", "1"));
	now = now.plus(LoginAttempts.WINDOW);
	assertDoesNotThrow(() -> attempts.check("a@test.invalid", "1"));
    }

    @Test
    void successResetsTheCounter() {
	fail(LoginAttempts.MAX_PER_ADDRESS - 1, "a@test.invalid", "1");
	attempts.succeeded("a@test.invalid", "1");
	fail(1, "a@test.invalid", "1");
	assertDoesNotThrow(() -> attempts.check("a@test.invalid", "1"));
    }

    @Test
    void manyAddressesOnTheSameAccountAreBlockedToo() {
	for (int i = 0; i < LoginAttempts.MAX_PER_EMAIL; i++) {
	    attempts.failed("a@test.invalid", "adresse-" + i);
	}
	assertThrows(TooManyAttemptsException.class, () -> attempts.check("a@test.invalid", "nouvelle"));
    }

    @Test
    void oldFailuresAreForgotten() {
	fail(LoginAttempts.MAX_PER_ADDRESS - 1, "a@test.invalid", "1");
	now = now.plus(LoginAttempts.WINDOW).plus(Duration.ofSeconds(1));
	fail(1, "a@test.invalid", "1");
	assertDoesNotThrow(() -> attempts.check("a@test.invalid", "1"));
    }
}
