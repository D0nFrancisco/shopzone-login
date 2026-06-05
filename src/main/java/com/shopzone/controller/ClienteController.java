package com.shopzone.controller;

import com.shopzone.model.Producto;
import com.shopzone.model.Usuario;
import com.shopzone.service.CategoriaService;
import com.shopzone.service.PedidoService;
import com.shopzone.service.ProductoService;
import com.shopzone.service.UsuarioService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/cliente")
public class ClienteController {

    @Autowired private ProductoService productoService;
    @Autowired private CategoriaService categoriaService;
    @Autowired private PedidoService pedidoService;
    @Autowired private UsuarioService usuarioService;

    @GetMapping("/catalogo")
    public String catalogo(@RequestParam(required = false) String buscar,
                           @RequestParam(required = false) Long categoria,
                           HttpSession session,
                           Model model) {
        if (buscar != null && !buscar.isEmpty()) {
            model.addAttribute("productos", productoService.buscarPorNombre(buscar));
        } else if (categoria != null) {
            model.addAttribute("productos", productoService.buscarPorCategoria(categoria));
        } else {
            model.addAttribute("productos", productoService.listarActivos());
        }
        model.addAttribute("categorias", categoriaService.listarActivas());
        model.addAttribute("buscar", buscar);
        model.addAttribute("categoriaSeleccionada", categoria);
        Map<Long, Integer> carrito = obtenerCarrito(session);
        int totalItems = carrito.values().stream().mapToInt(Integer::intValue).sum();
        model.addAttribute("totalItems", totalItems);
       
        return "cliente/catalogo";
    }

    @GetMapping("/producto/{id}")
    public String detalle(@PathVariable Long id, Model model) {
        return productoService.buscarPorId(id).map(p -> {
            model.addAttribute("producto", p);
            return "cliente/detalle";
        }).orElse("redirect:/cliente/catalogo");
    }

    @PostMapping("/carrito/agregar")
public String agregarAlCarrito(@RequestParam Long idProducto,
                               @RequestParam Integer cantidad,
                               HttpSession session,
                               RedirectAttributes redirectAttributes) {
    Producto producto = productoService.buscarPorId(idProducto).orElse(null);
    if (producto == null) return "redirect:/cliente/catalogo";

    Map<Long, Integer> carrito = obtenerCarrito(session);
    int cantidadActual = carrito.getOrDefault(idProducto, 0);
    int nuevaCantidad = cantidadActual + cantidad;

    if (nuevaCantidad > producto.getStock()) {
        redirectAttributes.addFlashAttribute("error", "Stock insuficiente.");
        return "redirect:/cliente/catalogo";
    }

    carrito.put(idProducto, nuevaCantidad);
    session.setAttribute("carrito", carrito);
    redirectAttributes.addFlashAttribute("productoAgregado", producto.getNombre());
    return "redirect:/cliente/catalogo";
}

    @GetMapping("/carrito")
    public String verCarrito(HttpSession session, Model model) {
        Map<Long, Integer> carrito = obtenerCarrito(session);
        Map<Producto, Integer> items = new HashMap<>();
        java.math.BigDecimal subtotal = java.math.BigDecimal.ZERO;

        for (Map.Entry<Long, Integer> entry : carrito.entrySet()) {
            productoService.buscarPorId(entry.getKey()).ifPresent(p -> {
                items.put(p, entry.getValue());
            });
        }

        for (Map.Entry<Producto, Integer> entry : items.entrySet()) {
            subtotal = subtotal.add(entry.getKey().getPrecio()
                    .multiply(java.math.BigDecimal.valueOf(entry.getValue())));
        }

        java.math.BigDecimal iva = subtotal.multiply(new java.math.BigDecimal("0.19"));
        java.math.BigDecimal total = subtotal.add(iva);

        model.addAttribute("items", items);
        model.addAttribute("subtotal", subtotal);
        model.addAttribute("iva", iva);
        model.addAttribute("total", total);
        return "cliente/carrito";
    }

    @PostMapping("/carrito/actualizar")
    public String actualizarCarrito(@RequestParam Long idProducto,
                                    @RequestParam Integer cantidad,
                                    HttpSession session) {
        Map<Long, Integer> carrito = obtenerCarrito(session);
        if (cantidad <= 0) {
            carrito.remove(idProducto);
        } else {
            carrito.put(idProducto, cantidad);
        }
        session.setAttribute("carrito", carrito);
        return "redirect:/cliente/carrito";
    }

    @PostMapping("/carrito/eliminar")
    public String eliminarDelCarrito(@RequestParam Long idProducto, HttpSession session) {
        Map<Long, Integer> carrito = obtenerCarrito(session);
        carrito.remove(idProducto);
        session.setAttribute("carrito", carrito);
        return "redirect:/cliente/carrito";
    }

    @GetMapping("/checkout")
    public String checkout(HttpSession session, Model model, Authentication authentication) {
        Map<Long, Integer> carrito = obtenerCarrito(session);
        if (carrito.isEmpty()) return "redirect:/cliente/carrito";

        Map<Producto, Integer> items = new HashMap<>();
        java.math.BigDecimal subtotal = java.math.BigDecimal.ZERO;

        for (Map.Entry<Long, Integer> entry : carrito.entrySet()) {
            productoService.buscarPorId(entry.getKey()).ifPresent(p -> items.put(p, entry.getValue()));
        }
        for (Map.Entry<Producto, Integer> entry : items.entrySet()) {
            subtotal = subtotal.add(entry.getKey().getPrecio()
                    .multiply(java.math.BigDecimal.valueOf(entry.getValue())));
        }

        java.math.BigDecimal iva = subtotal.multiply(new java.math.BigDecimal("0.19"));

        model.addAttribute("items", items);
        model.addAttribute("subtotal", subtotal);
        model.addAttribute("iva", iva);
        model.addAttribute("total", subtotal.add(iva));

        usuarioService.buscarPorCorreo(authentication.getName())
                .ifPresent(u -> model.addAttribute("usuario", u));

        return "cliente/checkout";
    }

    @PostMapping("/checkout")
    public String confirmarPedido(@RequestParam String direccionEntrega,
                                  @RequestParam String metodoPago,
                                  HttpSession session,
                                  Authentication authentication,
                                  RedirectAttributes redirectAttributes) {
        Map<Long, Integer> carrito = obtenerCarrito(session);
        if (carrito.isEmpty()) return "redirect:/cliente/carrito";

        Usuario usuario = usuarioService.buscarPorCorreo(authentication.getName()).orElse(null);
        if (usuario == null) return "redirect:/login";

        try {
            var pedido = pedidoService.crearPedido(usuario, carrito, direccionEntrega, metodoPago);
            session.removeAttribute("carrito");
            redirectAttributes.addFlashAttribute("pedidoId", pedido.getIdPedido());
            return "redirect:/cliente/pedidos";
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/cliente/checkout";
        }
    }

    @GetMapping("/pedidos")
    public String misPedidos(Authentication authentication, Model model) {
        usuarioService.buscarPorCorreo(authentication.getName()).ifPresent(u -> {
            model.addAttribute("pedidos", pedidoService.listarPorUsuario(u.getIdUsuario()));
        });
        return "cliente/pedidos";
    }

    @PostMapping("/pedidos/{id}/cancelar")
    public String cancelarPedido(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        pedidoService.cancelarPedido(id);
        redirectAttributes.addFlashAttribute("mensaje", "Pedido cancelado.");
        return "redirect:/cliente/pedidos";
    }

    @SuppressWarnings("unchecked")
    private Map<Long, Integer> obtenerCarrito(HttpSession session) {
        Map<Long, Integer> carrito = (Map<Long, Integer>) session.getAttribute("carrito");
        if (carrito == null) {
            carrito = new HashMap<>();
            session.setAttribute("carrito", carrito);
        }
        return carrito;
    }
}