package com.teddy_blue.dtos;

import java.util.List;

/** Criteres de recherche des annonces. Tous sont facultatifs et se cumulent. */
public record AnnonceSearch(String q, List<Long> localityId, Long categoryId, Long sharingMethodId, Long skillId) {
}
