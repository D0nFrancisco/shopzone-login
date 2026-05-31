package com.shopzone.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * ClienteController — Controlador para la zona del cliente autenticado.
 *
 * Todas las rutas bajo /cliente/** están protegidas por SecurityConfig
 * (solo ROLE_CLIENTE puede acceder).
 */
@Controller
@RequestMapping("/cliente")
public class ClienteController {

    /**
     * Catálogo de productos (RF-05).
     * Muestra el nombre del usuario logueado desde el objeto Authentication.
     */
    @GetMapping("/catalogo")
    public String catalogo(Authentication authentication, Model model) {
        // Authentication contiene los datos del usuario logueado
        model.addAttribute("correoUsuario", authentication.getName());
        return "cliente/catalogo"; // → templates/cliente/catalogo.html
    }
}
