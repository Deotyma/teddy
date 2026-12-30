package com.teddy_blue.Controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.teddy_blue.Entities.User;
import com.teddy_blue.Services.UserService;
import com.teddy_blue.dtos.UserProfile;
import com.teddy_blue.dtos.UserUpdate;

import jakarta.validation.Valid;

/** Chaque membre n'accede qu'a son propre compte. */
@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
	this.userService = userService;
    }

    @GetMapping("/{id}")
    public UserProfile getUserById(@AuthenticationPrincipal User current, @PathVariable Long id) {
	checkSelf(current, id);
	return userService.getProfile(id);
    }

    @PutMapping("/{id}")
    public UserProfile updateUser(@AuthenticationPrincipal User current, @PathVariable Long id,
	    @RequestBody @Valid UserUpdate inputs) {
	checkSelf(current, id);
	return userService.updateUser(id, inputs);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@AuthenticationPrincipal User current, @PathVariable Long id) {
	checkSelf(current, id);
	userService.deleteUser(id);
	return ResponseEntity.ok().build();
    }

    private static void checkSelf(User current, Long id) {
	if (!current.getId().equals(id)) {
	    throw new AccessDeniedException("Ce compte appartient a un autre membre.");
	}
    }
}
