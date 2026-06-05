package com.shopzone.repository;

import com.shopzone.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ProductoRepository extends JpaRepository<Producto, Long> {
    List<Producto> findByActivoTrue();
    List<Producto> findByActivoTrueAndNombreContainingIgnoreCase(String nombre);
    List<Producto> findByActivoTrueAndCategoriaIdCategoria(Long idCategoria);
}