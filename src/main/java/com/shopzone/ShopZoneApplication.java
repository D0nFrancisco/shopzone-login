package com.shopzone;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * ShopZone — Punto de entrada de la aplicación Spring Boot.
 *
 * @SpringBootApplication combina:
 *   - @Configuration: clase de configuración Spring
 *   - @EnableAutoConfiguration: configura automáticamente según dependencias
 *   - @ComponentScan: escanea todos los componentes del paquete com.shopzone
 */
@SpringBootApplication
public class ShopZoneApplication {

    public static void main(String[] args) {
        SpringApplication.run(ShopZoneApplication.class, args);
    }
}
