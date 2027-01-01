package com.teddy_blue.Repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import com.teddy_blue.Entities.Locality;

public interface LocalityRepository
	extends JpaRepository<Locality, Long> {

    Optional<Locality> findByZipCodeAndCityCode(
	    String zipCode, String cityCode);
    
    List<Locality> findByZipCode(String zipCode);

    List<Locality> findByZipCodeContaining(String zipCode);

    @Modifying
    @Query(value = """
	    INSERT INTO t_localities(zip_code, city_code, longitude, latitude)
	    VALUES (:zipCode, :cityCode, :longitude, :latitude)
	    ON CONFLICT DO NOTHING""", nativeQuery = true)
    void insertIfAbsent(String zipCode, String cityCode, Double longitude, Double latitude);

}
