package com.teddy_blue.Services;

import com.teddy_blue.dtos.UserProfile;
import com.teddy_blue.dtos.UserUpdate;

public interface UserService {

    UserProfile getProfile(Long id);

    UserProfile updateUser(Long id, UserUpdate inputs);

    /** Supprime le compte, ses annonces et leurs photos. */
    void deleteUser(Long id);
}
