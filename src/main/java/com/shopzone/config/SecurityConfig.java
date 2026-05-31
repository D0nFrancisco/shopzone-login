package com.shopzone.config;

import com.shopzone.service.UsuarioDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

/**
 * SecurityConfig — Configuración central de Spring Security para ShopZone.
 *
 * ¿Qué hace esta clase?
 * 1. Define qué URLs son públicas y cuáles requieren autenticación.
 * 2. Configura la página de login personalizada (Thymeleaf).
 * 3. Redirige al usuario según su ROL después de hacer login.
 * 4. Configura el logout.
 * 5. Registra el PasswordEncoder (BCrypt) para hashear contraseñas.
 *
 * Diagrama del flujo de seguridad:
 *
 *  [Request] → [SecurityFilterChain] → ¿URL pública?
 *                                          SÍ → acceso directo
 *                                          NO → ¿hay sesión activa?
 *                                                  SÍ → ¿tiene el rol requerido?
 *                                                          SÍ → acceso
 *                                                          NO → /403
 *                                                  NO  → redirige a /login
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private UsuarioDetailsService usuarioDetailsService;

    // ================================================================
    // 1. PasswordEncoder — BCrypt (más seguro que SHA-256 del proyecto
    //    original: incluye salt automático y factor de costo ajustable)
    // ================================================================
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12); // factor de costo = 12
    }

    // ================================================================
    // 2. SecurityFilterChain — Define las reglas de acceso HTTP
    // ================================================================
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
            // ------------------------------------------------------------
            // 2.1 AUTORIZACIÓN DE RUTAS
            // ------------------------------------------------------------
            .authorizeHttpRequests(auth -> auth

                // Recursos estáticos y páginas públicas
                .requestMatchers(
                    "/",
                    "/registro",
                    "/registro/**",
                    "/login",
                    "/css/**",
                    "/js/**",
                    "/images/**",
                    "/webjars/**"
                ).permitAll()

                // Solo ADMIN puede acceder al panel de administración (RF-04)
                .requestMatchers("/admin/**").hasRole("ADMIN")

                // Solo CLIENTE puede acceder a su zona personal (RF-04)
                .requestMatchers("/cliente/**").hasRole("CLIENTE")

                // Cualquier otra ruta requiere autenticación
                .anyRequest().authenticated()
            )

            // ------------------------------------------------------------
            // 2.2 FORMULARIO DE LOGIN personalizado con Thymeleaf
            // ------------------------------------------------------------
            .formLogin(form -> form
                // URL de la página de login (GET → muestra el formulario)
                .loginPage("/login")

                // URL donde se envía el formulario (POST → Spring Security procesa)
                .loginProcessingUrl("/login")

                // Nombres de los campos del formulario HTML
                .usernameParameter("correo")
                .passwordParameter("contrasena")

                // Redirección exitosa según ROL (implementa HU-02)
                .successHandler(customSuccessHandler())

                // Si las credenciales son incorrectas → vuelve al login con error
                .failureUrl("/login?error=true")

                // Permitir acceso sin autenticación
                .permitAll()
            )

            // ------------------------------------------------------------
            // 2.3 LOGOUT (RF-03 — invalida la sesión HTTP)
            // ------------------------------------------------------------
            .logout(logout -> logout
                // URL del botón "Cerrar sesión"
                .logoutRequestMatcher(new AntPathRequestMatcher("/logout"))

                // Página destino después del logout
                .logoutSuccessUrl("/login?logout=true")

                // Invalida la sesión HTTP y borra la cookie JSESSIONID
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            )

            // ------------------------------------------------------------
            // 2.4 MANEJO DE ERRORES DE ACCESO
            // ------------------------------------------------------------
            .exceptionHandling(ex -> ex
                // Si un usuario autenticado no tiene el rol requerido → 403
                .accessDeniedPage("/403")
            )

            // ------------------------------------------------------------
            // 2.5 SESIÓN (RNF-02 — expiración en 30 min configurada en
            //     application.properties: server.servlet.session.timeout=30m)
            // ------------------------------------------------------------
            .sessionManagement(session -> session
                .maximumSessions(1) // Un solo login por usuario a la vez
            );

        return http.build();
    }

    // ================================================================
    // 3. AuthenticationManager — Conecta Spring Security con nuestra BD
    // ================================================================
    @Bean
    public AuthenticationManager authenticationManager(HttpSecurity http) throws Exception {
        AuthenticationManagerBuilder builder =
                http.getSharedObject(AuthenticationManagerBuilder.class);

        builder
            .userDetailsService(usuarioDetailsService) // Nuestra implementación
            .passwordEncoder(passwordEncoder());        // BCrypt para comparar hashes

        return builder.build();
    }

    // ================================================================
    // 4. CustomSuccessHandler — Redirige según el ROL tras el login
    //    Admin  → /admin/dashboard
    //    Cliente → /cliente/catalogo
    // ================================================================
    @Bean
    public org.springframework.security.web.authentication.AuthenticationSuccessHandler customSuccessHandler() {
        return (request, response, authentication) -> {
            boolean esAdmin = authentication.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

            if (esAdmin) {
                response.sendRedirect("/admin/dashboard");
            } else {
                response.sendRedirect("/cliente/catalogo");
            }
        };
    }
}
