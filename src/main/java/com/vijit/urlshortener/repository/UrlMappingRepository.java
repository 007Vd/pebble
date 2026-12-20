package com.vijit.urlshortener.repository;

import com.vijit.urlshortener.entity.UrlMapping;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface UrlMappingRepository extends JpaRepository<UrlMapping, Long> {

    @Query(value = "SELECT nextval('url_mapping_seq')", nativeQuery = true)
    Long nextMappingId();

    @EntityGraph(attributePaths = "url")
    Optional<UrlMapping> findByShortCode(String shortCode);

    boolean existsByShortCode(String shortCode);
}
