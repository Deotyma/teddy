package com.teddy_blue.Services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.teddy_blue.Entities.User;
import com.teddy_blue.Repositories.UserRepository;
import com.teddy_blue.dtos.UserProfile;
import com.teddy_blue.dtos.UserUpdate;

import jakarta.persistence.EntityNotFoundException;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final AnnonceService annonceService;

    public UserServiceImpl(UserRepository userRepository, AnnonceService annonceService) {
	this.userRepository = userRepository;
	this.annonceService = annonceService;
    }

    @Override
    @Transactional(readOnly = true)
    public UserProfile getProfile(Long id) {
	return UserProfile.of(find(id));
    }

    @Override
    public UserProfile updateUser(Long id, UserUpdate inputs) {
	User user = find(id);
	user.setFirstName(inputs.firstName());
	user.setLastName(inputs.lastName());
	user.setNickName(inputs.nickName());
	return UserProfile.of(userRepository.saveAndFlush(user));
    }

    @Override
    public void deleteUser(Long id) {
	annonceService.deletePhotosOfUser(id);
	// Les annonces partent avec le compte (ON DELETE CASCADE)
	userRepository.deleteById(id);
    }

    private User find(Long id) {
	return userRepository.findById(id)
		.orElseThrow(() -> new EntityNotFoundException("User not found"));
    }
}
