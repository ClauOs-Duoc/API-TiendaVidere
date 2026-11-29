package com.api.TiendaVidere.service;

import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.stereotype.Service;

import com.api.TiendaVidere.model.Categoria;
import com.api.TiendaVidere.repository.CategoriaRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;

    public List<Categoria> listarCategorias() {
        return categoriaRepository.findAll();
    }

    public Categoria crearCategoria(String nombre) {
        String limpio = nombre.trim();
        if (categoriaRepository.existsByNombreCategoriaIgnoreCase(limpio)) {
            throw new IllegalArgumentException("Ya existe una categoría con ese nombre");
        }
        Categoria categoria = new Categoria();
        categoria.setNombreCategoria(limpio);
        return categoriaRepository.save(categoria);
    }

    public void eliminarCategoria(Integer id) {
        if (!categoriaRepository.existsById(id)) {
            throw new NoSuchElementException("La categoría no existe");
        }
        categoriaRepository.deleteById(id);
    }
}