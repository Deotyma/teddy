package com.teddy_blue.Services;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.teddy_blue.Entities.Locality;
import com.teddy_blue.Repositories.LocalityRepository;
import com.teddy_blue.Services.CommuneDirectory.Commune;

@Service
public class LocalityServiceImpl implements LocalityService {

    private static final Logger LOG = LoggerFactory.getLogger(LocalityServiceImpl.class);

    private final LocalityRepository localityRepository;
    private final CommuneDirectory communeDirectory;

    public LocalityServiceImpl(LocalityRepository localityRepository, CommuneDirectory communeDirectory) {
	this.localityRepository = localityRepository;
	this.communeDirectory = communeDirectory;
    }

    @Override
    public Optional<Locality> getLocalityById(Long id) {
	return localityRepository.findById(id);
    }

    @Override
    public List<Locality> getAllLocalities() {
	return localityRepository.findAll();
    }

    @Override
    @Transactional
    public Optional<Locality> findOrCreate(String zipCode, String city) {
	String zip = zipCode.strip();
	Optional<Locality> known = match(localityRepository.findByZipCode(zip), city);
	if (known.isPresent()) {
	    return known;
	}
	return communeDirectory.findByZipCode(zip).stream()
		.filter(commune -> normalize(commune.nom()).equals(normalize(city))).findFirst()
		.flatMap(commune -> {
		    // Sans effet si un autre membre vient d'ajouter la meme ville
		    localityRepository.insertIfAbsent(zip, commune.nom(), commune.longitude(), commune.latitude());
		    return localityRepository.findByZipCodeAndCityCode(zip, commune.nom());
		});
    }

    @Override
    public List<Locality> search(String zipCode) {
	String zip = zipCode.strip();
	if (!CommuneDirectory.isZipCode(zip)) {
	    return localityRepository.findByZipCodeContaining(zip);
	}
	List<Locality> known = localityRepository.findByZipCode(zip);
	List<Locality> result = new ArrayList<>(known);
	try {
	    for (Commune commune : communeDirectory.findByZipCode(zip)) {
		if (match(known, commune.nom()).isEmpty()) {
		    result.add(toLocality(zip, commune));
		}
	    }
	} catch (CommuneDirectoryException ex) {
	    LOG.warn("Annuaire des communes indisponible, seules les villes connues sont proposees", ex);
	}
	return result;
    }

    private static Locality toLocality(String zipCode, Commune commune) {
	Locality locality = new Locality();
	locality.setZipCode(zipCode);
	locality.setCityCode(commune.nom());
	locality.setLongitude(commune.longitude());
	locality.setLatitude(commune.latitude());
	return locality;
    }

    private static Optional<Locality> match(List<Locality> localities, String city) {
	String wanted = normalize(city);
	return localities.stream().filter(locality -> normalize(locality.getCityCode()).equals(wanted)).findFirst();
    }

    /** "Vitry-sur-Seine", "VITRY SUR SEINE" et "vitry sur seine" sont la meme ville. */
    private static String normalize(String city) {
	return Normalizer.normalize(city, Normalizer.Form.NFD).replaceAll("\\p{M}", "")
		.toLowerCase(Locale.ROOT).replace("œ", "oe").replace("æ", "ae")
		.replaceAll("[^a-z0-9]+", " ").strip();
    }
}
