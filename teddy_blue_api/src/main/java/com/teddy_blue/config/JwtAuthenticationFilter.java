package com.teddy_blue.config;

import java.io.IOException;

import org.jspecify.annotations.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    
    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;
    
    public JwtAuthenticationFilter(JwtService jwtService, UserDetailsService userDetailsService) {
   	this.jwtService = jwtService;
	this.userDetailsService = userDetailsService;
       }
    
    @Override
    protected void doFilterInternal(
	    @NonNull HttpServletRequest request,
	    @NonNull HttpServletResponse response,
	    @NonNull FilterChain filterChain)
	    throws ServletException, IOException {
		final String authHeader = request.getHeader("Authorization");
		if ((authHeader==null) || !authHeader.startsWith("Bearer ")) {
		    filterChain.doFilter(request, response);
		    return;
		}
		try {
		    authenticate(request, authHeader.substring(7));
		} catch (JwtException | IllegalArgumentException | UsernameNotFoundException ex) {
		    // Jeton invalide, expire ou compte supprime : la requete continue
		    // sans utilisateur, et les pages protegees repondront 401.
		    SecurityContextHolder.clearContext();
		}
		filterChain.doFilter(request, response);
		  }

    private void authenticate(HttpServletRequest request, String jwt) {
	String userEmail = jwtService.extractUsername(jwt);
	if ((userEmail == null) || (SecurityContextHolder.getContext().getAuthentication() != null)) {
	    return;
	}
	UserDetails userDetails = this.userDetailsService.loadUserByUsername(userEmail);
	if (jwtService.isTokenValid(jwt, userDetails)) {
	    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
		    userDetails, null, userDetails.getAuthorities());
	    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
	    SecurityContextHolder.getContext().setAuthentication(authToken);
	}
    }
}
