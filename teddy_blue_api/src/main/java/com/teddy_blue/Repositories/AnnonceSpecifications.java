package com.teddy_blue.Repositories;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import org.springframework.data.jpa.domain.Specification;

import com.teddy_blue.Entities.Annonce;
import com.teddy_blue.dtos.AnnonceSearch;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Predicate;

/** Traduit les criteres de recherche en conditions sur les annonces. */
public final class AnnonceSpecifications {

    private static final String ACCENTS = "ÀÁÂÃÄÅÇÈÉÊËÌÍÎÏÑÒÓÔÕÖÙÚÛÜÝàáâãäåçèéêëìíîïñòóôõöùúûüýÿ";
    private static final String LETTERS = "AAAAAACEEEEIIIINOOOOOUUUUYaaaaaaceeeeiiiinooooouuuuyy";

    /** Le site est public : une recherche tres longue ne doit pas ralentir la base. */
    private static final int MAX_WORDS = 10;

    private AnnonceSpecifications() {
    }

    public static Specification<Annonce> matching(AnnonceSearch search) {
	return (annonce, query, cb) -> {
	    List<Predicate> conditions = new ArrayList<>();
	    words(search.q()).forEach(word -> conditions.add(cb.or(
		    contains(cb, annonce.get("title"), word),
		    contains(cb, annonce.get("textAnnonce"), word))));
	    placeWords(search.place()).forEach(word -> conditions.add(word.matches("\\d+")
		    ? cb.like(annonce.get("locality").get("zipCode"), word + "%")
		    : hasWordStartingWith(cb, annonce.get("locality").get("cityCode"), word)));
	    if (search.localityId() != null && !search.localityId().isEmpty()) {
		conditions.add(annonce.get("locality").get("id").in(search.localityId()));
	    }
	    if (search.categoryId() != null) {
		conditions.add(cb.equal(annonce.get("category").get("id"), search.categoryId()));
	    }
	    if (search.sharingMethodId() != null) {
		conditions.add(cb.equal(annonce.get("sharingMethod").get("id"), search.sharingMethodId()));
	    }
	    if (search.skillId() != null) {
		conditions.add(cb.equal(annonce.join("skills").get("id"), search.skillId()));
	    }
	    return cb.and(conditions.toArray(Predicate[]::new));
	};
    }

    private static Stream<String> words(String text) {
	return text == null ? Stream.empty()
		: Stream.of(text.strip().split("\\s+")).filter(word -> !word.isEmpty()).limit(MAX_WORDS);
    }

    /** "Saint-Denis (93)" donne Saint, Denis et 93. */
    private static Stream<String> placeWords(String place) {
	return place == null ? Stream.empty() : words(place.replaceAll("[^\\p{L}\\p{M}\\p{N}]+", " "));
    }

    private static Predicate hasWordStartingWith(CriteriaBuilder cb, Expression<String> name, String word) {
	Expression<String> spaced = cb.function("translate", String.class, name, cb.literal("-'’"), cb.literal("   "));
	return contains(cb, cb.concat(" ", spaced), " " + word);
    }

    /** Ni les majuscules ni les accents ne comptent ; % et _ sont des caracteres ordinaires. */
    private static Predicate contains(CriteriaBuilder cb, Expression<String> text, String word) {
	return cb.greaterThan(cb.locate(simplify(cb, text), simplify(cb, cb.literal(word))), 0);
    }

    private static Expression<String> simplify(CriteriaBuilder cb, Expression<String> text) {
	return cb.lower(cb.function("translate", String.class, text, cb.literal(ACCENTS), cb.literal(LETTERS)));
    }
}
