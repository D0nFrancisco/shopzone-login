package com.shopzone.controller;

import com.shopzone.model.Usuario;
import com.shopzone.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * AuthController — Controlador para autenticación de usuarios.
 *
 * Maneja las rutas:
 *  GET  /login       → muestra formulario de login
 *  GET  /registro    → muestra formulario de registro
 *  POST /registro    → procesa el registro del nuevo cliente
 *  GET  /403         → página de acceso denegado
 *
 * NOTA: El POST /login NO está aquí porque Spring Security lo intercepta
 * automáticamente según la configuración en SecurityConfig.
 */
@Controller
public class AuthController {

    @Autowired
    private UsuarioService usuarioService;

    // ================================================================
    // LOGIN — Spring Security maneja el POST, nosotros solo la vista GET
    // ================================================================

    @GetMapping("/login")
    public String mostrarLogin(
            @RequestParam(value = "error", required = false) String error,
            @RequestParam(value = "logout", required = false) String logout,
            Model model) {

        if (error != null) {
            model.addAttribute("errorMsg", "Correo o contraseña incorrectos. Intenta de nuevo.");
        }
        if (logout != null) {
            model.addAttribute("logoutMsg", "Has cerrado sesión exitosamente.");
        }

        return "auth/login"; // → templates/auth/login.html
    }

    // ================================================================
    // REGISTRO — RF-01 / HU-01
    // ================================================================

    @GetMapping("/registro")
    public String mostrarRegistro(Model model) {
        // Se pasa un objeto vacío para el binding del formulario Thymeleaf
        model.addAttribute("usuario", new Usuario());
        return "auth/registro"; // → templates/auth/registro.html
    }

    @PostMapping("/registro")
    public String procesarRegistro(
            @Valid @ModelAttribute("usuario") Usuario usuario,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        // 1. Validar campos del formulario (anotaciones @NotBlank, @Email, etc.)
        if (bindingResult.hasErrors()) {
            return "auth/registro";
        }

        // 2. Validar longitud mínima de contraseña (criterio HU-01)
        if (usuario.getContrasena().length() < 8) {
            model.addAttribute("errorContrasena", "La contraseña debe tener mínimo 8 caracteres.");
            return "auth/registro";
        }

        // 3. Intentar registrar (puede lanzar excepción si el correo ya existe)
        try {
            usuarioService.registrarCliente(usuario);
            // Registro exitoso → redirige al login con mensaje
            redirectAttributes.addFlashAttribute("registroExitoso",
                "¡Registro exitoso! Ya puedes iniciar sesión en ShopZone.");
            return "redirect:/login";

        } catch (IllegalArgumentException e) {
            model.addAttribute("errorCorreo", e.getMessage());
            return "auth/registro";
        }
    }

    // ================================================================
    // PÁGINAS DE ERROR
    // ================================================================

    @GetMapping("/403")
    public String accesoDenegado() {
        return "auth/403"; // → templates/auth/403.html
    }

    @GetMapping("/")
    public String index() {
        return "redirect:/login";
    }
}
