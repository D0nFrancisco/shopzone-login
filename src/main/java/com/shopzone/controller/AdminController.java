package com.shopzone.controller;

import com.shopzone.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * AdminController — Controlador del panel de administración.
 *
 * Todas las rutas bajo /admin/** están protegidas por SecurityConfig
 * (solo ROLE_ADMIN puede acceder).
 *
 * Implementa parcialmente RF-23 (gestionar usuarios).
 */
@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private UsuarioService usuarioService;

    /**
     * Dashboard principal del administrador.
     * Muestra estadísticas básicas y menú de navegación.
     */
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("totalUsuarios", usuarioService.listarTodos().size());
        model.addAttribute("totalClientes", usuarioService.listarClientes().size());
        return "admin/dashboard"; // → templates/admin/dashboard.html
    }

    /**
     * Listado de todos los usuarios (RF-23).
     */
    @GetMapping("/usuarios")
    public String listarUsuarios(Model model) {
        model.addAttribute("usuarios", usuarioService.listarTodos());
        return "admin/usuarios";
    }

    /**
     * Activa o desactiva una cuenta de usuario (RF-23).
     */
    @PostMapping("/usuarios/{id}/toggle")
    public String toggleUsuario(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        usuarioService.toggleActivo(id);
        redirectAttributes.addFlashAttribute("mensaje", "Estado de cuenta actualizado.");
        return "redirect:/admin/usuarios";
    }
}
