package com.teddy_blue.dtos;

import java.util.List;

/**
 * Criteres de recherche des annonces. Tous sont facultatifs et se cumulent.
 * place est un texte libre : ville, code postal ou debut de l'un des deux.
 */
public record AnnonceSearch(String q, String place, List<Long> localityId, Long categoryId, Long sharingMethodId, Long skillId) {
}
