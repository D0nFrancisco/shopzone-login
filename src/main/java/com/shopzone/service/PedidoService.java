package com.shopzone.service;

import com.shopzone.model.*;
import com.shopzone.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class PedidoService {

    @Autowired
    private PedidoRepository pedidoRepository;

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private PagoRepository pagoRepository;

    @Transactional
    public Pedido crearPedido(Usuario usuario, Map<Long, Integer> carrito,
                               String direccion, String metodoPago) {

        Pedido pedido = new Pedido();
        pedido.setUsuario(usuario);
        pedido.setDireccionEntrega(direccion);
        pedido.setEstado("Pendiente");

        BigDecimal subtotal = BigDecimal.ZERO;
        List<DetallePedido> detalles = new java.util.ArrayList<>();

        for (Map.Entry<Long, Integer> entry : carrito.entrySet()) {
            Producto producto = productoRepository.findById(entry.getKey())
                    .orElseThrow(() -> new RuntimeException("Producto no encontrado"));

            if (producto.getStock() < entry.getValue()) {
                throw new RuntimeException("Stock insuficiente para: " + producto.getNombre());
            }

            // Descontar stock
            producto.setStock(producto.getStock() - entry.getValue());
            productoRepository.save(producto);

            DetallePedido detalle = new DetallePedido();
            detalle.setPedido(pedido);
            detalle.setProducto(producto);
            detalle.setCantidad(entry.getValue());
            detalle.setPrecioUnitario(producto.getPrecio());
            detalle.setSubtotal(producto.getPrecio().multiply(BigDecimal.valueOf(entry.getValue())));

            subtotal = subtotal.add(detalle.getSubtotal());
            detalles.add(detalle);
        }

        BigDecimal iva = subtotal.multiply(new BigDecimal("0.19"));
        BigDecimal total = subtotal.add(iva);

        pedido.setSubtotal(subtotal);
        pedido.setIva(iva);
        pedido.setTotal(total);
        pedido.setDetalles(detalles);

        Pedido pedidoGuardado = pedidoRepository.save(pedido);

        Pago pago = new Pago();
        pago.setPedido(pedidoGuardado);
        pago.setMetodoPago(metodoPago);
        pago.setEstadoPago("Pendiente");
        pagoRepository.save(pago);

        return pedidoGuardado;
    }

    public List<Pedido> listarPorUsuario(Long idUsuario) {
        return pedidoRepository.findByUsuarioIdUsuarioOrderByFechaPedidoDesc(idUsuario);
    }

    public Optional<Pedido> buscarPorId(Long id) {
        return pedidoRepository.findById(id);
    }

    public List<Pedido> listarTodos() {
        return pedidoRepository.findAll();
    }

    public void cambiarEstado(Long idPedido, String estado) {
        pedidoRepository.findById(idPedido).ifPresent(p -> {
            p.setEstado(estado);
            pedidoRepository.save(p);
        });
    }

    public void cancelarPedido(Long idPedido) {
        pedidoRepository.findById(idPedido).ifPresent(p -> {
            if (p.getEstado().equals("Pendiente")) {
                p.setEstado("Cancelado");
                pedidoRepository.save(p);
            }
        });
    }
    public java.util.Map<String, Object> getReporte() {
    java.util.Map<String, Object> reporte = new java.util.HashMap<>();
    List<Pedido> todos = pedidoRepository.findAll();

    java.math.BigDecimal totalIngresos = todos.stream()
            .filter(p -> !p.getEstado().equals("Cancelado"))
            .map(Pedido::getTotal)
            .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);

    java.util.Map<String, Long> pedidosPorEstado = todos.stream()
            .collect(java.util.stream.Collectors.groupingBy(Pedido::getEstado, java.util.stream.Collectors.counting()));

    java.util.Map<String, Integer> productosMasVendidos = new java.util.HashMap<>();
    todos.stream()
            .filter(p -> !p.getEstado().equals("Cancelado"))
            .flatMap(p -> p.getDetalles().stream())
            .forEach(d -> productosMasVendidos.merge(d.getProducto().getNombre(), d.getCantidad(), Integer::sum));

    reporte.put("totalIngresos", totalIngresos);
    reporte.put("totalPedidos", todos.size());
    reporte.put("pedidosPorEstado", pedidosPorEstado);
    reporte.put("productosMasVendidos", productosMasVendidos);
    return reporte;
}
    
}