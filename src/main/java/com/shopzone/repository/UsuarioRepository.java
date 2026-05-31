package com.shopzone.repository;

import com.shopzone.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * UsuarioRepository — Capa de acceso a datos para la entidad Usuario.
 *
 * Spring Data JPA genera automáticamente las implementaciones SQL
 * a partir de los nombres de los métodos (convención de nombres).
 *
 * Equivale al patrón DAO del proyecto original con JDBC.
 */
@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    /**
     * Busca un usuario por correo (usado por Spring Security para autenticar).
     * SQL generado: SELECT * FROM usuarios WHERE correo = ?
     */
    Optional<Usuario> findByCorreo(String correo);

    /**
     * Verifica si ya existe un correo registrado (validación en registro RF-01).
     */
    boolean existsByCorreo(String correo);

    /**
     * Lista todos los clientes registrados (panel admin RF-23).
     */
    List<Usuario> findByRol(String rol);

    /**
     * Lista clientes activos/inactivos.
     */
    List<Usuario> findByActivoTrue();
}
