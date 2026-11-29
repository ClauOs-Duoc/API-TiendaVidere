package com.api.TiendaVidere.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.api.TiendaVidere.model.Region;

@Repository
public interface RegionRepository extends JpaRepository<Region, Integer> {
    boolean existsByNombreRegionIgnoreCase(String nombreRegion);
}