package com.teddy_blue.Services;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.task.TaskExecutor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.teddy_blue.Entities.User;
import com.teddy_blue.Repositories.UserRepository;
import com.teddy_blue.config.JwtService;
import com.teddy_blue.config.LoginAttempts;
import com.teddy_blue.config.ResetRequests;

import io.jsonwebtoken.JwtException;

@Service
public class PasswordResetServiceImpl implements PasswordResetService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final ResetRequests resetRequests;
    private final LoginAttempts loginAttempts;
    private final AccountMailer mailer;
    private final TaskExecutor executor;

    public PasswordResetServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService,
	    ResetRequests resetRequests, LoginAttempts loginAttempts, AccountMailer mailer,
	    @Qualifier("applicationTaskExecutor") TaskExecutor executor) {
	this.userRepository = userRepository;
	this.passwordEncoder = passwordEncoder;
	this.jwtService = jwtService;
	this.resetRequests = resetRequests;
	this.loginAttempts = loginAttempts;
	this.mailer = mailer;
	this.executor = executor;
    }

    @Override
    public void requestLink(String email, String address) {
	mailer.checkReady();
	resetRequests.count(email, address);
	// En arriere-plan : le temps de reponse ne dit pas si le compte existe
	executor.execute(() -> userRepository.findAllByEmailIgnoreCase(email)
		.forEach(user -> mailer.sendResetLink(user, jwtService.generateResetToken(user))));
    }

    @Override
    public void resetPassword(String token, String password, String address) {
	User user = findByToken(token);
	user.setPassword(passwordEncoder.encode(password));
	userRepository.save(user);
	loginAttempts.forget(user.getEmail(), address);
	executor.execute(() -> mailer.sendPasswordChanged(user));
    }

    private User findByToken(String token) {
	try {
	    return userRepository.findById(jwtService.extractResetUserId(token))
		    .filter(user -> jwtService.isResetTokenFor(token, user))
		    .orElseThrow(InvalidResetLinkException::new);
	} catch (JwtException | IllegalArgumentException ex) {
	    throw new InvalidResetLinkException();
	}
    }
}
