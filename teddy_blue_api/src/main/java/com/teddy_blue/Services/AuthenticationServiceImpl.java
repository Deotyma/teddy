package com.teddy_blue.Services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.teddy_blue.Entities.Role;
import com.teddy_blue.Entities.User;
import com.teddy_blue.Repositories.UserRepository;
import com.teddy_blue.config.JwtService;
import com.teddy_blue.config.LoginAttempts;
import com.teddy_blue.dtos.AuthenticationRequest;
import com.teddy_blue.dtos.AuthenticationResponse;
import com.teddy_blue.dtos.RegisterRequest;

@Service
public class AuthenticationServiceImpl implements AuthenticationService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final LoginAttempts loginAttempts;
    
    @Autowired
    public AuthenticationServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService, AuthenticationManager authenticationManager, LoginAttempts loginAttempts) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
	this.authenticationManager = authenticationManager;
	this.loginAttempts = loginAttempts;
    }
    
    @Override
    public AuthenticationResponse register(RegisterRequest request) {
	    if (userRepository.existsByEmail(request.getEmail())) {
	        throw new DataIntegrityViolationException("L'email est déjà utilisé.");
	    }

	    User newUser = new User();
	    newUser.setEmail(request.getEmail());
	    newUser.setPassword(passwordEncoder.encode(request.getPassword()));
	    newUser.setFirstName(request.getFirstName());  // Assurez-vous que cette méthode est appelée
	    newUser.setLastName(request.getLastName());    // Assurez-vous que cette méthode est appelée
	    newUser.setNickName(request.getNickName());    // Assurez-vous que cette méthode est appelée
	    newUser.setRole(Role.USER); // Définir le rôle de l'utilisateur

	    User savedUser = userRepository.save(newUser);
	    String jwtToken = jwtService.generateToken(savedUser);
	    return AuthenticationResponse.builder()
	            .accessToken(jwtToken)
	            .build();
	}

    @Override
public AuthenticationResponse authenticate(AuthenticationRequest request, String address) {
    loginAttempts.check(request.getEmail(), address);
    try {
        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));
    } catch (AuthenticationException ex) {
        loginAttempts.failed(request.getEmail(), address);
        throw ex;
    }
    loginAttempts.succeeded(request.getEmail(), address);
    User user = userRepository.findByEmail(request.getEmail())
            .orElseThrow(() -> new UsernameNotFoundException("Utilisateur non trouvé"));
    String jwtToken = jwtService.generateToken(user);
    
    return AuthenticationResponse.builder()
                    .accessToken(jwtToken)
                    .userId(user.getId())
                    .build();

    }
}
