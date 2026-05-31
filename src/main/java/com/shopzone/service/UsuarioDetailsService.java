package com.shopzone.service;

import com.shopzone.model.Usuario;
import com.shopzone.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Service;
import org.springframework.security.authentication.DisabledException;

import java.util.List;

/**
 * UsuarioDetailsService — Implementa UserDetailsService de Spring Security.
 *
 * ¿Cómo funciona?
 * Spring Security, al recibir un intento de login, llama a loadUserByUsername().
 * Nosotros le decimos que "username" es el correo del usuario.
 * Spring compara la contraseña ingresada con la hasheada en BD usando BCrypt.
 *
 * Si el usuario no existe → lanza UsernameNotFoundException.
 * Si la cuenta está inactiva → lanza DisabledException.
 */
@Service
public class UsuarioDetailsService implements UserDetailsService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Override
    public UserDetails loadUserByUsername(String correo) throws UsernameNotFoundException {

        // 1. Buscar el usuario en la BD por correo
        Usuario usuario = usuarioRepository.findByCorreo(correo)
                .orElseThrow(() ->
                    new UsernameNotFoundException("No existe una cuenta con el correo: " + correo)
                );

        // 2. Verificar si la cuenta está activa
        if (!usuario.getActivo()) {
            throw new DisabledException("La cuenta está desactivada. Contacta al administrador.");
        }

        // 3. Asignar el rol → Spring Security usa el prefijo ROLE_
        //    rol "admin"   → ROLE_ADMIN
        //    rol "cliente" → ROLE_CLIENTE
        String roleSpring = "ROLE_" + usuario.getRol().toUpperCase();

        // 4. Retornar el UserDetails con correo, contraseña hasheada y rol
        return new org.springframework.security.core.userdetails.User(
                usuario.getCorreo(),
                usuario.getContrasena(),
                List.of(new SimpleGrantedAuthority(roleSpring))
        );
    }
}
