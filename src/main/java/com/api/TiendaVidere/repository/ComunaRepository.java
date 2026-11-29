package com.api.TiendaVidere.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.api.TiendaVidere.model.Comuna;

@Repository
public interface ComunaRepository extends JpaRepository<Comuna, Integer> {
    List<Comuna> findByRegionIdRegionOrderByNombreComunaAsc(Integer idRegion);
    boolean existsByNombreComunaIgnoreCaseAndRegionIdRegion(String nombreComuna, Integer idRegion);
}