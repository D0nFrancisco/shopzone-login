package com.shopzone.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

/**
 * Entidad Usuario — mapea la tabla `usuarios` de shopzone_db.
 *
 * Campos:
 *  - id_usuario  → PK auto-incremental
 *  - nombre, apellido, correo, contrasena, telefono, direccion
 *  - rol         → "cliente" o "admin"
 *  - activo      → permite desactivar cuentas (RF-23)
 *  - fecha_registro → se asigna automáticamente al crear
 */
@Entity
@Table(name = "usuarios")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_usuario")
    private Long idUsuario;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 80)
    @Column(nullable = false, length = 80)
    private String nombre;

    @NotBlank(message = "El apellido es obligatorio")
    @Size(max = 80)
    @Column(nullable = false, length = 80)
    private String apellido;

    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "Formato de correo inválido")
    @Column(nullable = false, unique = true, length = 120)
    private String correo;

    /**
     * Se almacena hasheada con BCrypt (Spring Security).
     * El documento original indica SHA-256, pero BCrypt es más seguro
     * y es el estándar de Spring Security.
     */
    @NotBlank(message = "La contraseña es obligatoria")
    @Column(name = "contrasena", nullable = false)
    private String contrasena;

    @Size(max = 20)
    @Column(length = 20)
    private String telefono;

    @Column(columnDefinition = "TEXT")
    private String direccion;

    /**
     * Rol del usuario: "cliente" o "admin".
     * Spring Security usará este campo para los roles ROLE_CLIENTE / ROLE_ADMIN.
     */
    @Column(nullable = false, length = 10)
    private String rol = "cliente";

    /**
     * Indica si la cuenta está activa. El admin puede desactivar cuentas (RF-23).
     */
    @Column(nullable = false)
    private Boolean activo = true;

    @Column(name = "fecha_registro")
    private LocalDateTime fechaRegistro;

    /**
     * Se ejecuta automáticamente antes de insertar el registro.
     */
    @PrePersist
    public void prePersist() {
        this.fechaRegistro = LocalDateTime.now();
        if (this.rol == null) this.rol = "cliente";
        if (this.activo == null) this.activo = true;
    }
}
