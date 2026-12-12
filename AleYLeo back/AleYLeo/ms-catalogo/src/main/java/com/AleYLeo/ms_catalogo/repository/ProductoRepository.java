package com.AleYLeo.ms_catalogo.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.AleYLeo.ms_catalogo.model.Producto;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Long> {
    List<Producto> findByCategoria_IdCategoria(Integer idCategoria);
    List<Producto> findByNombreContainingIgnoreCase(String nombre);
    Optional<Producto> findByCodigoQr(String codigoQr);
    boolean existsByNombre(String nombre);
}