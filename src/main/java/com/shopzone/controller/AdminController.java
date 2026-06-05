package com.shopzone.controller;

import com.shopzone.model.Categoria;
import com.shopzone.model.Producto;
import com.shopzone.service.CategoriaService;
import com.shopzone.service.PedidoService;
import com.shopzone.service.ProductoService;
import com.shopzone.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired private UsuarioService usuarioService;
    @Autowired private ProductoService productoService;
    @Autowired private CategoriaService categoriaService;
    @Autowired private PedidoService pedidoService;

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("totalUsuarios", usuarioService.listarTodos().size());
        model.addAttribute("totalProductos", productoService.listarActivos().size());
        model.addAttribute("totalPedidos", pedidoService.listarTodos().size());
        return "admin/dashboard";
    }

    // --- PRODUCTOS ---
    @GetMapping("/productos")
    public String listarProductos(Model model) {
        model.addAttribute("productos", productoService.listarTodos());
        return "admin/productos";
    }

    @GetMapping("/productos/nuevo")
    public String nuevoProducto(Model model) {
        model.addAttribute("producto", new Producto());
        model.addAttribute("categorias", categoriaService.listarTodas());
        return "admin/producto-form";
    }

    @GetMapping("/productos/{id}/editar")
    public String editarProducto(@PathVariable Long id, Model model) {
        return productoService.buscarPorId(id).map(p -> {
            model.addAttribute("producto", p);
            model.addAttribute("categorias", categoriaService.listarTodas());
            return "admin/producto-form";
        }).orElse("redirect:/admin/productos");
    }

    @PostMapping("/productos/guardar")
    public String guardarProducto(@ModelAttribute Producto producto,
                                  @RequestParam Long idCategoria,
                                  RedirectAttributes redirectAttributes) {
        categoriaService.buscarPorId(idCategoria).ifPresent(producto::setCategoria);
        productoService.guardar(producto);
        redirectAttributes.addFlashAttribute("mensaje", "Producto guardado.");
        return "redirect:/admin/productos";
    }

    @PostMapping("/productos/{id}/eliminar")
    public String eliminarProducto(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        productoService.eliminar(id);
        redirectAttributes.addFlashAttribute("mensaje", "Producto desactivado.");
        return "redirect:/admin/productos";
    }

    // --- CATEGORIAS ---
    @GetMapping("/categorias")
    public String listarCategorias(Model model) {
        model.addAttribute("categorias", categoriaService.listarTodas());
        return "admin/categorias";
    }

    @PostMapping("/categorias/guardar")
    public String guardarCategoria(@ModelAttribute Categoria categoria,
                                   RedirectAttributes redirectAttributes) {
        categoriaService.guardar(categoria);
        redirectAttributes.addFlashAttribute("mensaje", "Categoría guardada.");
        return "redirect:/admin/categorias";
    }

    @PostMapping("/categorias/{id}/eliminar")
    public String eliminarCategoria(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        categoriaService.eliminar(id);
        redirectAttributes.addFlashAttribute("mensaje", "Categoría eliminada.");
        return "redirect:/admin/categorias";
    }

    // --- PEDIDOS ---
    @GetMapping("/pedidos")
    public String listarPedidos(Model model) {
        model.addAttribute("pedidos", pedidoService.listarTodos());
        return "admin/pedidos";
    }

    @PostMapping("/pedidos/{id}/estado")
    public String cambiarEstado(@PathVariable Long id,
                                @RequestParam String estado,
                                RedirectAttributes redirectAttributes) {
        pedidoService.cambiarEstado(id, estado);
        redirectAttributes.addFlashAttribute("mensaje", "Estado actualizado.");
        return "redirect:/admin/pedidos";
    }

    // --- USUARIOS ---
    @GetMapping("/usuarios")
    public String listarUsuarios(Model model) {
        model.addAttribute("usuarios", usuarioService.listarTodos());
        return "admin/usuarios";
    }

    @PostMapping("/usuarios/{id}/toggle")
    public String toggleUsuario(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        usuarioService.toggleActivo(id);
        redirectAttributes.addFlashAttribute("mensaje", "Estado de cuenta actualizado.");
        return "redirect:/admin/usuarios";
    }
    @GetMapping("/reporte")
public String reporte(Model model) {
    model.addAttribute("reporte", pedidoService.getReporte());
    return "admin/reporte";
}
}