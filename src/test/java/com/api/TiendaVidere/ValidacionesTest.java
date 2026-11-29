package com.api.TiendaVidere;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.api.TiendaVidere.dto.ItemPedidoRequest;
import com.api.TiendaVidere.dto.NombreRequest;
import com.api.TiendaVidere.dto.PedidoRequest;
import com.api.TiendaVidere.model.Producto;
import com.api.TiendaVidere.model.Usuario;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;

class ValidacionesTest {

    private static Validator validador;

    @BeforeAll
    static void crearValidador() {
        validador = Validation.buildDefaultValidatorFactory().getValidator();
    }

    // Devuelve los nombres de los campos que fallaron
    private <T> Set<String> camposInvalidos(T objeto) {
        return validador.validate(objeto).stream()
            .map(v -> v.getPropertyPath().toString())
            .collect(Collectors.toSet());
    }

    private Producto productoValido() {
        Producto producto = new Producto();
        producto.setNombreProducto("Poción");
        producto.setStock(5);
        producto.setPrecio(100);
        return producto;
    }

    private Usuario usuarioValido() {
        Usuario usuario = new Usuario();
        usuario.setNombreUsuario("Ana");
        usuario.setCorreo("ana@correo.com");
        usuario.setContrasenna("clave1");
        return usuario;
    }

    @Test
    void producto_valido_noTieneErrores() {
        assertTrue(camposInvalidos(productoValido()).isEmpty());
    }

    @Test
    void producto_sinNombre_falla() {
        Producto producto = productoValido();
        producto.setNombreProducto("  ");

        assertEquals(Set.of("nombreProducto"), camposInvalidos(producto));
    }

    @Test
    void producto_conStockYPrecioNegativos_fallaEnAmbos() {
        Producto producto = productoValido();
        producto.setStock(-1);
        producto.setPrecio(-5);

        assertEquals(Set.of("stock", "precio"), camposInvalidos(producto));
    }

    @Test
    void producto_conNombreMuyLargo_falla() {
        Producto producto = productoValido();
        producto.setNombreProducto("x".repeat(61));

        assertEquals(Set.of("nombreProducto"), camposInvalidos(producto));
    }

    @Test
    void usuario_valido_noTieneErrores() {
        assertTrue(camposInvalidos(usuarioValido()).isEmpty());
    }

    @Test
    void usuario_conCorreoInvalido_falla() {
        Usuario usuario = usuarioValido();
        usuario.setCorreo("esto-no-es-un-correo");

        assertEquals(Set.of("correo"), camposInvalidos(usuario));
    }

    @Test
    void usuario_conContrasenaVacia_falla() {
        Usuario usuario = usuarioValido();
        usuario.setContrasenna("  ");

        assertEquals(Set.of("contrasenna"), camposInvalidos(usuario));
    }

    @Test
    void usuario_conNombreDeMasDe30Caracteres_falla() {
        Usuario usuario = usuarioValido();
        usuario.setNombreUsuario("n".repeat(31));

        assertEquals(Set.of("nombreUsuario"), camposInvalidos(usuario));
    }

    @Test
    void pedido_sinProductos_falla() {
        PedidoRequest pedido = new PedidoRequest(1, 1, 1, 5, "Calle Falsa 123", List.of());

        assertEquals(Set.of("items"), camposInvalidos(pedido));
    }

    @Test
    void pedido_conCantidadCero_falla_conSuMensaje() {
        PedidoRequest pedido = new PedidoRequest(1, 1, 1, 5, "Calle Falsa 123",
            List.of(new ItemPedidoRequest(3, 0)));

        Set<ConstraintViolation<PedidoRequest>> errores = validador.validate(pedido);

        assertEquals(1, errores.size());
        assertEquals("La cantidad mínima es 1", errores.iterator().next().getMessage());
    }

    @Test
    void pedido_conDireccionVacia_falla() {
        PedidoRequest pedido = new PedidoRequest(1, 1, 1, 5, " ",
            List.of(new ItemPedidoRequest(3, 1)));

        assertEquals(Set.of("direccion"), camposInvalidos(pedido));
    }

    @Test
    void nombreRequest_vacioOMuyLargo_falla() {
        assertEquals(Set.of("nombre"), camposInvalidos(new NombreRequest("")));
        assertEquals(Set.of("nombre"), camposInvalidos(new NombreRequest("n".repeat(31))));
    }
}