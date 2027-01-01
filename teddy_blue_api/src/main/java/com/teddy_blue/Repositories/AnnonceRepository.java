package com.teddy_blue.Repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import com.teddy_blue.Entities.Annonce;
import com.teddy_blue.Entities.Locality;

public interface AnnonceRepository extends JpaRepository<Annonce, Long>, JpaSpecificationExecutor<Annonce> {

    Optional<Annonce> findProjectedDetailById(Long id);

    List<Annonce> findByUserId(Long userId);

    @Query("SELECT DISTINCT l FROM Annonce a JOIN a.locality l ORDER BY l.cityCode, l.zipCode")
    List<Locality> findLocalities();

    @SuppressWarnings("null")
    @Override
    Page<Annonce> findAll(Pageable pageable);

}
