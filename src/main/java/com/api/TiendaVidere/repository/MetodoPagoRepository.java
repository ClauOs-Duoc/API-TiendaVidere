package com.api.TiendaVidere.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.api.TiendaVidere.model.MetodoPago;

@Repository
public interface MetodoPagoRepository extends JpaRepository<MetodoPago, Integer> {
    boolean existsByNombreMetodoPagoIgnoreCase(String nombreMetodoPago);
}