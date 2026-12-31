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

    /** Toutes les annonces, ou celles d'une competence si skillId est donne. */
    List<AnnonceItem> getAllAnnonces(Long skillId);

    Optional<AnnonceItem> getAnnonceById(Long id);
    AnnonceContact getContact(Long id);

    /** Supprime les photos de toutes les annonces d'un membre. */
    void deletePhotosOfUser(Long userId);

    List<AnnonceItem> getAnnoncesByUserId(Long userId);
    List<AnnonceItem> getLatestThreeAnnonces();
}
