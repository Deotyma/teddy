package com.teddy_blue.Services;

public interface PasswordResetService {

    /** Envoie le lien si un compte existe. La reponse est la meme dans tous les cas. */
    void requestLink(String email, String address);

    /** Enregistre le nouveau mot de passe et deconnecte les appareils deja connectes. */
    void resetPassword(String token, String password, String address);
}
