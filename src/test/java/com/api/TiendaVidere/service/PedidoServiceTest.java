package com.api.TiendaVidere.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.api.TiendaVidere.dto.ItemPedidoRequest;
import com.api.TiendaVidere.dto.PedidoRequest;
import com.api.TiendaVidere.model.Comuna;
import com.api.TiendaVidere.model.MetodoEnvio;
import com.api.TiendaVidere.model.MetodoPago;
import com.api.TiendaVidere.model.Pedido;
import com.api.TiendaVidere.model.Producto;
import com.api.TiendaVidere.model.Usuario;
import com.api.TiendaVidere.repository.ComunaRepository;
import com.api.TiendaVidere.repository.MetodoEnvioRepository;
import com.api.TiendaVidere.repository.MetodoPagoRepository;
import com.api.TiendaVidere.repository.PedidoRepository;
import com.api.TiendaVidere.repository.ProductoRepository;
import com.api.TiendaVidere.repository.UsuarioRepository;

@ExtendWith(MockitoExtension.class)
class PedidoServiceTest {

    @Mock
    private PedidoRepository pedidoRepository;
    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private ProductoRepository productoRepository;
    @Mock
    private MetodoPagoRepository metodoPagoRepository;
    @Mock
    private MetodoEnvioRepository metodoEnvioRepository;
    @Mock
    private ComunaRepository comunaRepository;

    @InjectMocks
    private PedidoService pedidoService;

    private Usuario usuario;
    private MetodoPago metodoPago;
    private MetodoEnvio metodoEnvio;
    private Comuna comuna;
    private Producto producto;

    @BeforeEach
    void prepararDatos() {
        usuario = new Usuario();
        usuario.setIdUsuario(1);
        usuario.setNombreUsuario("Ana");

        metodoPago = new MetodoPago();
        metodoPago.setIdMetodoPago(1);
        metodoPago.setNombreMetodoPago("Monedas de oro");

        metodoEnvio = new MetodoEnvio();
        metodoEnvio.setIdMetodoEnvio(1);
        metodoEnvio.setNombreMetodoEnvio("Dragón mensajero");

        comuna = new Comuna();
        comuna.setIdComuna(5);
        comuna.setNombreComuna("Maipú");

        producto = new Producto();
        producto.setIdProducto(3);
        producto.setNombreProducto("Poción de Maná");
        producto.setStock(10);
        producto.setPrecio(100);
    }

    // Deja listos los datos que el servicio busca siempre al crear un pedido
    private void simularUsuarioYMetodos() {
        when(usuarioRepository.findById(1)).thenReturn(Optional.of(usuario));
        when(metodoPagoRepository.findById(1)).thenReturn(Optional.of(metodoPago));
        when(metodoEnvioRepository.findById(1)).thenReturn(Optional.of(metodoEnvio));
    }

    private PedidoRequest crearRequest(Integer comunaId, Integer productoId, Integer cantidad) {
        return new PedidoRequest(1, 1, 1, comunaId, "  Calle Falsa 123  ",
            List.of(new ItemPedidoRequest(productoId, cantidad)));
    }

    @Test
    void crearPedido_datosCorrectos_calculaTotal_descuentaStock_yGuardaLaComuna() {
        simularUsuarioYMetodos();
        when(comunaRepository.findById(5)).thenReturn(Optional.of(comuna));
        when(productoRepository.findById(3)).thenReturn(Optional.of(producto));
        when(pedidoRepository.save(any(Pedido.class))).thenAnswer(inv -> inv.getArgument(0));

        Pedido pedido = pedidoService.crearPedido(crearRequest(5, 3, 2));

        assertEquals(200, pedido.getTotal());
        assertEquals(8, producto.getStock());
        assertEquals("Calle Falsa 123", pedido.getDireccion());
        assertEquals(comuna, pedido.getComuna());
        assertEquals(1, pedido.getDetalles().size());
        assertEquals(2, pedido.getDetalles().get(0).getCantidad());
        assertEquals(100, pedido.getDetalles().get(0).getPrecioUnitario());
        assertEquals(usuario, pedido.getUsuario());
    }

    @Test
    void crearPedido_sinComuna_funcionaYNoConsultaComunas() {
        simularUsuarioYMetodos();
        when(productoRepository.findById(3)).thenReturn(Optional.of(producto));
        when(pedidoRepository.save(any(Pedido.class))).thenAnswer(inv -> inv.getArgument(0));

        Pedido pedido = pedidoService.crearPedido(crearRequest(null, 3, 1));

        assertEquals(100, pedido.getTotal());
        verifyNoInteractions(comunaRepository);
    }

    @Test
    void crearPedido_stockInsuficiente_lanzaIllegalState_yNoGuarda() {
        simularUsuarioYMetodos();
        producto.setStock(1);
        when(productoRepository.findById(3)).thenReturn(Optional.of(producto));

        IllegalStateException error = assertThrows(IllegalStateException.class,
            () -> pedidoService.crearPedido(crearRequest(null, 3, 2)));

        assertTrue(error.getMessage().contains("Stock insuficiente"));
        assertEquals(1, producto.getStock());
        verify(pedidoRepository, never()).save(any(Pedido.class));
    }

    @Test
    void crearPedido_usuarioInexistente_lanzaNoSuchElementException() {
        when(usuarioRepository.findById(1)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class,
            () -> pedidoService.crearPedido(crearRequest(null, 3, 1)));

        verify(pedidoRepository, never()).save(any(Pedido.class));
    }

    @Test
    void crearPedido_productoInexistente_lanzaNoSuchElementException() {
        simularUsuarioYMetodos();
        when(productoRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class,
            () -> pedidoService.crearPedido(crearRequest(null, 99, 1)));

        verify(pedidoRepository, never()).save(any(Pedido.class));
    }

    @Test
    void crearPedido_comunaInexistente_lanzaNoSuchElementException() {
        simularUsuarioYMetodos();
        when(comunaRepository.findById(9999)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class,
            () -> pedidoService.crearPedido(crearRequest(9999, 3, 1)));

        verify(pedidoRepository, never()).save(any(Pedido.class));
    }

    @Test
    void listarPedidos_sinUsuario_devuelveTodos() {
        when(pedidoRepository.findAll()).thenReturn(List.of(new Pedido(), new Pedido()));

        assertEquals(2, pedidoService.listarPedidos(null).size());
    }

    @Test
    void listarPedidos_conUsuario_filtraPorEseUsuario() {
        when(pedidoRepository.findByUsuarioIdUsuario(1)).thenReturn(List.of(new Pedido()));

        assertEquals(1, pedidoService.listarPedidos(1).size());
        verify(pedidoRepository, never()).findAll();
    }

    @Test
    void buscarPedidoPorId_inexistente_lanzaNoSuchElementException() {
        when(pedidoRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () -> pedidoService.buscarPedidoPorId(99));
    }
}