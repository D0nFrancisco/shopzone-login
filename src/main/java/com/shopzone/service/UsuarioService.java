package com.shopzone.service;

import com.shopzone.model.Usuario;
import com.shopzone.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * UsuarioService — Lógica de negocio para la gestión de usuarios.
 *
 * Separa la lógica del controlador (equivale al patrón DAO/Service del proyecto original).
 */
@Service
public class UsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    /**
     * PasswordEncoder es inyectado desde SecurityConfig.
     * Usa BCryptPasswordEncoder para hashear y verificar contraseñas.
     */
    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * Registra un nuevo cliente (RF-01).
     *
     * Pasos:
     * 1. Verifica que el correo no esté registrado.
     * 2. Hashea la contraseña con BCrypt.
     * 3. Asigna rol "cliente" por defecto.
     * 4. Guarda en la BD.
     *
     * @throws IllegalArgumentException si el correo ya está registrado
     */
    public Usuario registrarCliente(Usuario usuario) {
        // Validar que el correo no exista (criterio de aceptación HU-01)
        if (usuarioRepository.existsByCorreo(usuario.getCorreo())) {
            throw new IllegalArgumentException("El correo ya está registrado en ShopZone.");
        }

        // Hashear contraseña antes de guardar (RNF-02)
        usuario.setContrasena(passwordEncoder.encode(usuario.getContrasena()));

        // Siempre registrar como cliente (nunca admin desde el formulario público)
        usuario.setRol("cliente");
        usuario.setActivo(true);

        return usuarioRepository.save(usuario);
    }

    /**
     * Busca un usuario por correo.
     */
    public Optional<Usuario> buscarPorCorreo(String correo) {
        return usuarioRepository.findByCorreo(correo);
    }

    /**
     * Lista todos los clientes (RF-23).
     */
    public List<Usuario> listarClientes() {
        return usuarioRepository.findByRol("cliente");
    }

    /**
     * Activa o desactiva una cuenta (RF-23).
     */
    public void toggleActivo(Long idUsuario) {
        usuarioRepository.findById(idUsuario).ifPresent(u -> {
            u.setActivo(!u.getActivo());
            usuarioRepository.save(u);
        });
    }

    /**
     * Lista todos los usuarios (admin view).
     */
    public List<Usuario> listarTodos() {
        return usuarioRepository.findAll();
    }
}
