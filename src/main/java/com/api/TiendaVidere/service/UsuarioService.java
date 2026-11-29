package com.api.TiendaVidere.service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.api.TiendaVidere.model.Comuna;
import com.api.TiendaVidere.model.Usuario;
import com.api.TiendaVidere.repository.ComunaRepository;
import com.api.TiendaVidere.repository.RolRepository;
import com.api.TiendaVidere.repository.UsuarioRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private static final String DOMINIO_ADMIN = "@tiendavidere.com";

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final ComunaRepository comunaRepository;

    public List<Usuario> listarUsuarios() {
        return usuarioRepository.findAll();
    }

    public Usuario buscarUsuarioPorId(Integer id) {
        return usuarioRepository.findById(id)
            .orElseThrow(() -> new NoSuchElementException("El usuario no existe"));
    }

    @Transactional
    public Usuario registrarUsuario(Usuario usuario) {
        String correo = usuario.getCorreo().trim().toLowerCase();
        if (usuarioRepository.existsByCorreo(correo)) {
            throw new IllegalArgumentException("Ya existe una cuenta con ese correo");
        }

        String nombreRol = correo.endsWith(DOMINIO_ADMIN) ? "ADMIN" : "CLIENTE";

        usuario.setIdUsuario(null);
        usuario.setCorreo(correo);
        usuario.setNombreUsuario(usuario.getNombreUsuario().trim());
        usuario.setComuna(null);
        usuario.setRol(rolRepository.findByNombreRol(nombreRol)
            .orElseThrow(() -> new NoSuchElementException("Falta el rol " + nombreRol + " en la base de datos")));

        return usuarioRepository.save(usuario);
    }

    public Optional<Usuario> autenticar(String correo, String contrasena) {
        return usuarioRepository.findByCorreo(correo.trim().toLowerCase())
            .filter(usuario -> usuario.getContrasenna().equals(contrasena));
    }

    @Transactional
    public Usuario cambiarNombre(Integer id, String nuevoNombre) {
        Usuario usuario = buscarUsuarioPorId(id);
        usuario.setNombreUsuario(nuevoNombre.trim());
        return usuarioRepository.save(usuario);
    }

    @Transactional
    public Usuario cambiarComuna(Integer id, Integer comunaId) {
        Usuario usuario = buscarUsuarioPorId(id);
        Comuna comuna = comunaRepository.findById(comunaId)
            .orElseThrow(() -> new NoSuchElementException("La comuna no existe"));
        usuario.setComuna(comuna);
        return usuarioRepository.save(usuario);
    }
}