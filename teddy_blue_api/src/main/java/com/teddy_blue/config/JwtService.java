package com.teddy_blue.config;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.Date;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.Map;
import java.util.function.Function;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import com.teddy_blue.Entities.User;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

    /** Duree de vie du lien envoye par e-mail. */
    public static final Duration RESET_DURATION = Duration.ofMinutes(30);

    private static final String PASSWORD_CLAIM = "pwd";
    private static final String RESET_CLAIM = "reset";

    @Value("${teddy_blue.security.jwt.secret}")
    private String secretKey;

    @Value("${teddy_blue.security.jwt.expiration}")
    private long expirationTime;

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    public String generateToken(UserDetails userDetails) {
        return generateToken(new HashMap<>(Map.of(PASSWORD_CLAIM, fingerprint(userDetails))), userDetails);
    }

    public String generateToken(
            Map<String, Object> extraClaims,
            UserDetails userDetails
    ) {
        return Jwts
                .builder()
                .claims(extraClaims)
                .subject(userDetails.getUsername())
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + (expirationTime * 1000)))
                .signWith(getSignInKey(), Jwts.SIG.HS256)
                .compact();
    }

    public boolean isTokenValid(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername())) && !isTokenExpired(token)
                && hasFingerprint(extractAllClaims(token), PASSWORD_CLAIM, userDetails);
    }

    /** Jeton du lien "mot de passe oublie". Il ne permet pas de se connecter. */
    public String generateResetToken(User user) {
        return Jwts
                .builder()
                .subject(String.valueOf(user.getId()))
                .claim(RESET_CLAIM, fingerprint(user))
                .expiration(new Date(System.currentTimeMillis() + RESET_DURATION.toMillis()))
                .signWith(getSignInKey(), Jwts.SIG.HS256)
                .compact();
    }

    /** Lit le numero du membre. Leve une exception si le jeton est faux ou expire. */
    public Long extractResetUserId(String token) {
        return Long.valueOf(extractAllClaims(token).getSubject());
    }

    /** Faux si le mot de passe a change depuis l'envoi du lien, donc si le lien a deja servi. */
    public boolean isResetTokenFor(String token, User user) {
        return hasFingerprint(extractAllClaims(token), RESET_CLAIM, user);
    }

    private static boolean hasFingerprint(Claims claims, String name, UserDetails user) {
        return fingerprint(user).equals(claims.get(name));
    }

    /**
     * Empreinte du mot de passe enregistre. Elle change avec lui, ce qui annule
     * tous les jetons donnes avant, sans rien stocker en base.
     */
    private static String fingerprint(UserDetails user) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(user.getPassword().getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest, 0, 16);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException(ex);
        }
    }

    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    private Claims extractAllClaims(String token) {
        return Jwts
                .parser()
                .verifyWith(getSignInKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private SecretKey getSignInKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}