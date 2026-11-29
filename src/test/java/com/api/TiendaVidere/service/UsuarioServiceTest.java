package com.api.TiendaVidere.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.NoSuchElementException;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.api.TiendaVidere.model.Comuna;
import com.api.TiendaVidere.model.Rol;
import com.api.TiendaVidere.model.Usuario;
import com.api.TiendaVidere.repository.ComunaRepository;
import com.api.TiendaVidere.repository.RolRepository;
import com.api.TiendaVidere.repository.UsuarioRepository;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private RolRepository rolRepository;

    @Mock
    private ComunaRepository comunaRepository;

    @InjectMocks
    private UsuarioService usuarioService;

    private Usuario crearUsuario(String nombre, String correo, String contrasena) {
        Usuario usuario = new Usuario();
        usuario.setNombreUsuario(nombre);
        usuario.setCorreo(correo);
        usuario.setContrasenna(contrasena);
        return usuario;
    }

    private Rol crearRol(String nombre) {
        Rol rol = new Rol();
        rol.setNombreRol(nombre);
        return rol;
    }

    @Test
    void registrarUsuario_correoNormal_creaClienteConDatosLimpios() {
        Usuario nuevo = crearUsuario("  Ana  ", "  ANA@Correo.com ", "clave1");
        Rol rolCliente = crearRol("CLIENTE");

        when(usuarioRepository.existsByCorreo("ana@correo.com")).thenReturn(false);
        when(rolRepository.findByNombreRol("CLIENTE")).thenReturn(Optional.of(rolCliente));
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        Usuario guardado = usuarioService.registrarUsuario(nuevo);

        assertEquals("ana@correo.com", guardado.getCorreo());
        assertEquals("Ana", guardado.getNombreUsuario());
        assertEquals("CLIENTE", guardado.getRol().getNombreRol());
        assertNull(guardado.getComuna());
    }

    @Test
    void registrarUsuario_correoDeLaTienda_creaAdmin() {
        Usuario nuevo = crearUsuario("Jefe", "jefe@tiendavidere.com", "clave1");
        Rol rolAdmin = crearRol("ADMIN");

        when(usuarioRepository.existsByCorreo("jefe@tiendavidere.com")).thenReturn(false);
        when(rolRepository.findByNombreRol("ADMIN")).thenReturn(Optional.of(rolAdmin));
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        Usuario guardado = usuarioService.registrarUsuario(nuevo);

        assertEquals("ADMIN", guardado.getRol().getNombreRol());
    }

    @Test
    void registrarUsuario_correoRepetido_lanzaExcepcion_yNoGuarda() {
        when(usuarioRepository.existsByCorreo("ana@correo.com")).thenReturn(true);

        assertThrows(IllegalArgumentException.class,
            () -> usuarioService.registrarUsuario(crearUsuario("Ana", "ana@correo.com", "clave1")));

        verify(usuarioRepository, never()).save(any(Usuario.class));
    }

    @Test
    void registrarUsuario_sinRolEnLaBase_lanzaNoSuchElementException() {
        when(usuarioRepository.existsByCorreo("ana@correo.com")).thenReturn(false);
        when(rolRepository.findByNombreRol("CLIENTE")).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class,
            () -> usuarioService.registrarUsuario(crearUsuario("Ana", "ana@correo.com", "clave1")));
    }

    @Test
    void autenticar_credencialesCorrectas_devuelveElUsuario() {
        Usuario existente = crearUsuario("Ana", "ana@correo.com", "clave1");
        when(usuarioRepository.findByCorreo("ana@correo.com")).thenReturn(Optional.of(existente));

        Optional<Usuario> resultado = usuarioService.autenticar("  ANA@correo.com", "clave1");

        assertTrue(resultado.isPresent());
    }

    @Test
    void autenticar_contrasenaIncorrecta_devuelveVacio() {
        Usuario existente = crearUsuario("Ana", "ana@correo.com", "clave1");
        when(usuarioRepository.findByCorreo("ana@correo.com")).thenReturn(Optional.of(existente));

        assertTrue(usuarioService.autenticar("ana@correo.com", "otraClave").isEmpty());
    }

    @Test
    void autenticar_correoInexistente_devuelveVacio() {
        when(usuarioRepository.findByCorreo("nadie@correo.com")).thenReturn(Optional.empty());

        assertTrue(usuarioService.autenticar("nadie@correo.com", "clave1").isEmpty());
    }

    @Test
    void cambiarNombre_usuarioExistente_guardaElNombreSinEspacios() {
        Usuario existente = crearUsuario("Ana", "ana@correo.com", "clave1");
        when(usuarioRepository.findById(1)).thenReturn(Optional.of(existente));
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        Usuario resultado = usuarioService.cambiarNombre(1, "  Ana María ");

        assertEquals("Ana María", resultado.getNombreUsuario());
    }

    @Test
    void cambiarComuna_comunaExistente_laAsignaAlUsuario() {
        Usuario existente = crearUsuario("Ana", "ana@correo.com", "clave1");
        Comuna comuna = new Comuna();
        comuna.setIdComuna(5);
        comuna.setNombreComuna("Maipú");

        when(usuarioRepository.findById(1)).thenReturn(Optional.of(existente));
        when(comunaRepository.findById(5)).thenReturn(Optional.of(comuna));
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        Usuario resultado = usuarioService.cambiarComuna(1, 5);

        assertEquals("Maipú", resultado.getComuna().getNombreComuna());
    }

    @Test
    void cambiarComuna_comunaInexistente_lanzaExcepcion_yNoGuarda() {
        Usuario existente = crearUsuario("Ana", "ana@correo.com", "clave1");
        when(usuarioRepository.findById(1)).thenReturn(Optional.of(existente));
        when(comunaRepository.findById(9999)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () -> usuarioService.cambiarComuna(1, 9999));

        verify(usuarioRepository, never()).save(any(Usuario.class));
    }

    @Test
    void buscarUsuarioPorId_inexistente_lanzaNoSuchElementException() {
        when(usuarioRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () -> usuarioService.buscarUsuarioPorId(99));
    }
}