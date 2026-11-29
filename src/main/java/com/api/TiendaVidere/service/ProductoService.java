package com.api.TiendaVidere.service;

import java.util.HashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.api.TiendaVidere.model.Categoria;
import com.api.TiendaVidere.model.Producto;
import com.api.TiendaVidere.repository.CategoriaRepository;
import com.api.TiendaVidere.repository.ProductoRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;

    public List<Producto> listarProductos() {
        return productoRepository.findAll();
    }

    public Producto buscarProductoPorId(Integer id) {
        return productoRepository.findById(id)
            .orElseThrow(() -> new NoSuchElementException("El producto no existe"));
    }

    @Transactional
    public Producto guardarProducto(Producto producto) {
        producto.setIdProducto(null); // siempre se crea como producto nuevo
        producto.setCategorias(resolverCategorias(producto.getCategorias()));
        return productoRepository.save(producto);
    }

    @Transactional
    public Producto actualizarProducto(Integer id, Producto datos) {
        Producto existente = buscarProductoPorId(id);
        existente.setNombreProducto(datos.getNombreProducto());
        existente.setStock(datos.getStock());
        existente.setPrecio(datos.getPrecio());
        existente.setDescripcion(datos.getDescripcion());
        existente.setEspecificaciones(datos.getEspecificaciones());
        existente.setAdvertencia(datos.getAdvertencia());
        existente.setImagenUrl(datos.getImagenUrl());
        existente.setCategorias(resolverCategorias(datos.getCategorias()));
        return productoRepository.save(existente);
    }

    @Transactional
    public void eliminarProducto(Integer id) {
        Producto existente = buscarProductoPorId(id);
        productoRepository.delete(existente);
        productoRepository.flush();
    }

    // Busca en la base las categorías reales a partir de los IDs recibidos
    private Set<Categoria> resolverCategorias(Set<Categoria> recibidas) {
        if (recibidas == null || recibidas.isEmpty()) {
            return new HashSet<>();
        }
        List<Integer> ids = recibidas.stream()
            .map(Categoria::getIdCategoria)
            .filter(Objects::nonNull)
            .toList();
        return new HashSet<>(categoriaRepository.findAllById(ids));
    }
}