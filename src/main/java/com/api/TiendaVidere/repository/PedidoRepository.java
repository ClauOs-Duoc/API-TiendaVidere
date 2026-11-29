package com.api.TiendaVidere.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.api.TiendaVidere.model.Pedido;

@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Integer> {

    List<Pedido> findByUsuarioIdUsuario(Integer idUsuario);

    long countByUsuarioIdUsuario(Integer idUsuario);
}