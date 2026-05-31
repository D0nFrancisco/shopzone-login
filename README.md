# ShopZone — Login con Spring Boot + Spring Security + Thymeleaf
### Corte 3 — Programación Java | UTS 2025
**Autores:** Frank David Gualdron Gomez & Julian Felipe Florez Suarez  
**Docente:** Ing. Carlos Adolfo Beltrán

---

## Descripción General

Este módulo implementa el sistema de autenticación completo de ShopZone usando:

| Tecnología | Rol en el proyecto |
|---|---|
| **Spring Boot 3.2** | Framework base, reemplaza Servlets + Tomcat manual |
| **Spring Security 6** | Autenticación, autorización y gestión de sesiones |
| **Thymeleaf** | Motor de plantillas HTML (reemplaza JSP) |
| **Spring Data JPA** | Acceso a datos (reemplaza JDBC manual + DAO) |
| **BCrypt** | Hasheo de contraseñas (mejora el SHA-256 original) |
| **MySQL 8.0** | Base de datos (misma que el proyecto original) |

---

## Estructura del Proyecto

```
shopzone-login/
├── src/main/
│   ├── java/com/shopzone/
│   │   ├── ShopZoneApplication.java       ← Punto de entrada Spring Boot
│   │   ├── config/
│   │   │   └── SecurityConfig.java        ← ★ Configuración Spring Security
│   │   ├── controller/
│   │   │   ├── AuthController.java        ← Rutas /login y /registro
│   │   │   ├── AdminController.java       ← Rutas /admin/**
│   │   │   └── ClienteController.java     ← Rutas /cliente/**
│   │   ├── model/
│   │   │   └── Usuario.java               ← Entidad JPA (tabla usuarios)
│   │   ├── repository/
│   │   │   └── UsuarioRepository.java     ← Consultas SQL automáticas (JPA)
│   │   └── service/
│   │       ├── UsuarioService.java        ← Lógica de negocio (registro, etc.)
│   │       └── UsuarioDetailsService.java ← ★ Puente Spring Security ↔ BD
│   └── resources/
│       ├── application.properties         ← Configuración BD y servidor
│       └── templates/
│           ├── auth/
│           │   ├── login.html             ← Formulario de login
│           │   ├── registro.html          ← Formulario de registro
│           │   └── 403.html               ← Página de acceso denegado
│           ├── admin/
│           │   ├── dashboard.html         ← Panel del administrador
│           │   └── usuarios.html          ← Gestión de usuarios (RF-23)
│           └── cliente/
│               └── catalogo.html          ← Página principal del cliente
└── database/
    └── shopzone_login.sql                 ← Script DDL + datos de prueba
```

---

## ¿Cómo funciona Spring Security? — Explicación Paso a Paso

### 1. El usuario accede a una URL protegida

```
Cliente escribe: http://localhost:8080/admin/dashboard
                            ↓
          SecurityFilterChain intercepta la petición
                            ↓
          ¿Hay sesión activa con ROLE_ADMIN?
               NO → redirige a /login
               SÍ → permite el acceso
```

### 2. El usuario envía el formulario de login

```
POST /login  (correo=admin@shopzone.com & contrasena=admin123)
                            ↓
     Spring Security llama a UsuarioDetailsService.loadUserByUsername()
                            ↓
     Se busca el usuario en la BD por correo (findByCorreo)
                            ↓
     BCryptPasswordEncoder.matches("admin123", hash_en_bd)
                  ↓ coincide        ↓ no coincide
         Crea sesión HTTP       → /login?error=true
                  ↓
     CustomSuccessHandler revisa el ROL:
        ROLE_ADMIN   → redirige a /admin/dashboard
        ROLE_CLIENTE → redirige a /cliente/catalogo
```

### 3. Cierre de sesión

```
POST /logout
    ↓
Spring Security invalida la sesión HTTP (HttpSession.invalidate())
    ↓
Elimina la cookie JSESSIONID del navegador
    ↓
Redirige a /login?logout=true
```

---

## Comparación: Proyecto Original vs. Spring Boot

| Aspecto | Proyecto Original (Corte 1-2) | Este módulo (Corte 3) |
|---|---|---|
| Backend | Servlets + JSP | Spring Boot + Thymeleaf |
| Autenticación | Manual (SQL + SHA-256 + if/else) | Spring Security (automático) |
| Hash contraseñas | SHA-256 sin salt | BCrypt con salt automático |
| Acceso a BD | JDBC manual + DAOs | Spring Data JPA |
| Sesiones | `request.getSession()` manual | Gestionadas por Spring Security |
| Roles | Condicional en cada Servlet | `hasRole()` declarativo |
| Servidor | Apache Tomcat independiente | Tomcat embebido en Spring Boot |

---

## Clases Clave Explicadas

### `SecurityConfig.java` — El corazón de la seguridad

```java
// Define qué URLs son públicas y cuáles requieren autenticación
.authorizeHttpRequests(auth -> auth
    .requestMatchers("/", "/registro", "/login", "/css/**").permitAll()
    .requestMatchers("/admin/**").hasRole("ADMIN")   // Solo admins
    .requestMatchers("/cliente/**").hasRole("CLIENTE") // Solo clientes
    .anyRequest().authenticated()
)
```

### `UsuarioDetailsService.java` — Puente entre Spring Security y la BD

```java
// Spring Security llama a este método cuando alguien intenta hacer login
public UserDetails loadUserByUsername(String correo) {
    Usuario usuario = usuarioRepository.findByCorreo(correo)
        .orElseThrow(() -> new UsernameNotFoundException("No existe"));
    
    // Convierte nuestro rol ("admin") al formato Spring Security ("ROLE_ADMIN")
    String roleSpring = "ROLE_" + usuario.getRol().toUpperCase();
    
    return new User(usuario.getCorreo(), usuario.getContrasena(),
                    List.of(new SimpleGrantedAuthority(roleSpring)));
}
```

### `login.html` — Thymeleaf + CSRF

```html
<!-- th:action genera la URL correcta Y agrega el token CSRF automáticamente -->
<form th:action="@{/login}" method="post">
    <!-- name="correo" coincide con usernameParameter("correo") en SecurityConfig -->
    <input type="email" name="correo">
    <input type="password" name="contrasena">
</form>
```

---

## Instalación y Ejecución

### Prerrequisitos
- Java 17 (JDK 17)
- Maven 3.8+
- MySQL 8.0 corriendo en localhost:3306

### Pasos

**1. Crear la base de datos:**
```sql
-- Ejecutar en MySQL Workbench o terminal
source database/shopzone_login.sql
```

**2. Configurar credenciales en `application.properties`:**
```properties
spring.datasource.password=TU_PASSWORD_MYSQL
```

**3. Compilar y ejecutar:**
```bash
mvn clean spring-boot:run
```

**4. Abrir en el navegador:**
```
http://localhost:8080/login
```

### Credenciales de prueba

| Usuario | Correo | Contraseña | Redirige a |
|---|---|---|---|
| Administrador | admin@shopzone.com | admin123 | /admin/dashboard |
| Cliente | frank@email.com | cliente123 | /cliente/catalogo |

---

## Integración con el Proyecto ShopZone

Para integrar este módulo en el proyecto completo del semestre:

1. **Copiar las dependencias del `pom.xml`** al proyecto existente.
2. **Agregar `SecurityConfig.java`** — define las reglas de acceso.
3. **Reemplazar los Servlets de login/registro** por los Controllers de Spring.
4. **Migrar los DAO de usuarios** al `UsuarioRepository` (JPA).
5. **Convertir las JSP de login** a Thymeleaf (`login.html`, `registro.html`).
6. Los demás módulos (catálogo, carrito, pedidos) siguen su desarrollo con Servlets/JSP o pueden migrarse a Spring MVC.

---

## Repositorio

📁 Estructura sugerida en GitHub:
```
shopzone/
├── README.md
├── pom.xml
├── database/
│   ├── shopzone_bd.sql          ← Script original del proyecto
│   └── shopzone_login.sql       ← Script de este módulo
└── src/
```
