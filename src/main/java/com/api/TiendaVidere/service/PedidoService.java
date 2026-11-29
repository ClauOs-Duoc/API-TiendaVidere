package com.api.TiendaVidere.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.api.TiendaVidere.dto.ItemPedidoRequest;
import com.api.TiendaVidere.dto.PedidoRequest;
import com.api.TiendaVidere.model.Comuna;
import com.api.TiendaVidere.model.DetallePedido;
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

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final UsuarioRepository usuarioRepository;
    private final ProductoRepository productoRepository;
    private final MetodoPagoRepository metodoPagoRepository;
    private final MetodoEnvioRepository metodoEnvioRepository;
    private final ComunaRepository comunaRepository;

    public List<Pedido> listarPedidos(Integer usuarioId) {
        if (usuarioId == null) {
            return pedidoRepository.findAll();
        }
        return pedidoRepository.findByUsuarioIdUsuario(usuarioId);
    }

    public Pedido buscarPedidoPorId(Integer id) {
        return pedidoRepository.findById(id)
            .orElseThrow(() -> new NoSuchElementException("El pedido no existe"));
    }

    @Transactional
    public Pedido crearPedido(PedidoRequest datos) {
        Usuario usuario = usuarioRepository.findById(datos.usuarioId())
            .orElseThrow(() -> new NoSuchElementException("El usuario no existe"));
        MetodoPago metodoPago = metodoPagoRepository.findById(datos.metodoPagoId())
            .orElseThrow(() -> new NoSuchElementException("El método de pago no existe"));
        MetodoEnvio metodoEnvio = metodoEnvioRepository.findById(datos.metodoEnvioId())
            .orElseThrow(() -> new NoSuchElementException("El método de envío no existe"));

        Pedido pedido = new Pedido();
        pedido.setUsuario(usuario);
        pedido.setMetodoPago(metodoPago);
        pedido.setMetodoEnvio(metodoEnvio);
        pedido.setDireccion(datos.direccion().trim());
        pedido.setFechaPedido(LocalDateTime.now());

        if (datos.comunaId() != null) {
            Comuna comuna = comunaRepository.findById(datos.comunaId())
                .orElseThrow(() -> new NoSuchElementException("La comuna no existe"));
            pedido.setComuna(comuna);
        }

        int total = 0;
        for (ItemPedidoRequest item : datos.items()) {
            Producto producto = productoRepository.findById(item.productoId())
                .orElseThrow(() -> new NoSuchElementException("El producto " + item.productoId() + " no existe"));

            if (producto.getStock() < item.cantidad()) {
                throw new IllegalStateException("Stock insuficiente de " + producto.getNombreProducto()
                    + " (quedan " + producto.getStock() + ")");
            }
            producto.setStock(producto.getStock() - item.cantidad());

            DetallePedido detalle = new DetallePedido();
            detalle.setPedido(pedido);
            detalle.setProducto(producto);
            detalle.setCantidad(item.cantidad());
            detalle.setPrecioUnitario(producto.getPrecio());
            pedido.getDetalles().add(detalle);

            total += producto.getPrecio() * item.cantidad();
        }
        pedido.setTotal(total);

        return pedidoRepository.save(pedido);
    }
}