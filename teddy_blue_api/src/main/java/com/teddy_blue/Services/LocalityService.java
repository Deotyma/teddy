package com.teddy_blue.Services;

import java.util.List;
import java.util.Optional;

import com.teddy_blue.Entities.Locality;

public interface LocalityService {

    Optional<Locality> getLocalityById(Long id);

    List<Locality> getAllLocalities();

    /**
     * La ville deja enregistree, sinon une nouvelle ligne creee d'apres
     * l'annuaire officiel. Vide si la ville n'existe pas a ce code postal.
     */
    Optional<Locality> findOrCreate(String zipCode, String city);

    /** Villes a proposer pendant la saisie d'un code postal, complet ou non. */
    List<Locality> search(String zipCode);
}
