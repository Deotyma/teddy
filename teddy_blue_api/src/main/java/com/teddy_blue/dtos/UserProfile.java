package com.teddy_blue.dtos;

import com.teddy_blue.Entities.User;

/** Profil renvoye au membre lui-meme. Ne contient jamais le mot de passe. */
public record UserProfile(Long id, String email, String firstName, String lastName, String nickName) {

    public static UserProfile of(User user) {
	return new UserProfile(user.getId(), user.getEmail(), user.getFirstName(), user.getLastName(),
		user.getNickName());
    }
}
