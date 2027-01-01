package com.teddy_blue.Services;

import java.util.List;
import java.util.Optional;

import com.teddy_blue.dtos.AnnonceContact;
import com.teddy_blue.dtos.AnnonceCreate;
import com.teddy_blue.dtos.AnnonceItem;
import com.teddy_blue.dtos.AnnonceSearch;
import com.teddy_blue.dtos.AnnonceUpdate;
import com.teddy_blue.dtos.SearchCriteria;

public interface AnnonceService {
    void deleteAnnonce(Long id, Long currentUserId);
    void updateAnnonce(Long id, AnnonceUpdate inputs, Long currentUserId);
    void createAnnonce(AnnonceCreate inputs, Long currentUserId);

    /** Annonces qui remplissent tous les criteres donnes, les plus recentes d'abord. */
    List<AnnonceItem> searchAnnonces(AnnonceSearch search);

    /** Ce qu'on peut choisir dans la recherche ; seulement les villes qui ont une annonce. */
    SearchCriteria getSearchCriteria();

    Optional<AnnonceItem> getAnnonceById(Long id);
    AnnonceContact getContact(Long id);

    /** Supprime les photos de toutes les annonces d'un membre. */
    void deletePhotosOfUser(Long userId);

    List<AnnonceItem> getAnnoncesByUserId(Long userId);
    List<AnnonceItem> getLatestThreeAnnonces();
}
