package com.teddy_blue.Services;

import java.util.List;
import java.util.Optional;

import com.teddy_blue.dtos.AnnonceContact;
import com.teddy_blue.dtos.AnnonceCreate;
import com.teddy_blue.dtos.AnnonceItem;
import com.teddy_blue.dtos.AnnonceUpdate;

public interface AnnonceService {
    void deleteAnnonce(Long id, Long currentUserId);
    void updateAnnonce(Long id, AnnonceUpdate inputs, Long currentUserId);
    void createAnnonce(AnnonceCreate inputs, Long currentUserId);
    Object getAllAnnonces();
    Optional<AnnonceItem> getAnnonceById(Long id);
    AnnonceContact getContact(Long id);

    /** Supprime les photos de toutes les annonces d'un membre. */
    void deletePhotosOfUser(Long userId);

    List<AnnonceItem> getAnnoncesByUserId(Long userId);
    List<AnnonceItem> getLatestThreeAnnonces();
}
