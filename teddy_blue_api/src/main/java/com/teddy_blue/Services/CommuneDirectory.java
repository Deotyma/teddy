package com.teddy_blue.Services;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/** Annuaire officiel des communes francaises (geo.api.gouv.fr). */
@Component
class CommuneDirectory {

    /** Coordonnees dans l'ordre de l'annuaire : longitude, puis latitude. */
    record Centre(List<Double> coordinates) {
    }

    record Commune(String nom, Centre centre) {

	Double longitude() {
	    return centre == null ? null : centre.coordinates().get(0);
	}

	Double latitude() {
	    return centre == null ? null : centre.coordinates().get(1);
	}
    }

    private final RestClient client;

    /** Evite d'interroger l'annuaire a chaque saisie du meme code postal. */
    private final Map<String, List<Commune>> cache = new ConcurrentHashMap<>();

    CommuneDirectory(@Value("${teddyblue.communes.url:https://geo.api.gouv.fr}") String url) {
	JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(
		HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build());
	factory.setReadTimeout(Duration.ofSeconds(4));
	this.client = RestClient.builder().baseUrl(url).requestFactory(factory).build();
    }

    static boolean isZipCode(String zipCode) {
	return (zipCode != null) && zipCode.matches("[0-9]{5}");
    }

    /** Communes d'un code postal complet ; liste vide si le code n'existe pas. */
    List<Commune> findByZipCode(String zipCode) {
	if (!isZipCode(zipCode)) {
	    return List.of();
	}
	List<Commune> known = cache.get(zipCode);
	if (known != null) {
	    return known;
	}
	try {
	    Commune[] found = client.get()
		    .uri(uri -> uri.path("/communes").queryParam("codePostal", zipCode)
			    .queryParam("fields", "nom,centre").build())
		    .retrieve().body(Commune[].class);
	    List<Commune> communes = found == null ? List.of() : List.of(found);
	    if (!communes.isEmpty()) {
		cache.put(zipCode, communes);
	    }
	    return communes;
	} catch (RestClientException ex) {
	    throw new CommuneDirectoryException(ex);
	}
    }
}
