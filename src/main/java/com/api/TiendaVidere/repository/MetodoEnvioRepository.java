package com.api.TiendaVidere.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.api.TiendaVidere.model.MetodoEnvio;

@Repository
public interface MetodoEnvioRepository extends JpaRepository<MetodoEnvio, Integer> {
    boolean existsByNombreMetodoEnvioIgnoreCase(String nombreMetodoEnvio);
}