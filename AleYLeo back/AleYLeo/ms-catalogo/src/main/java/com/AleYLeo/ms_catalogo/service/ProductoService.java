package com.AleYLeo.ms_catalogo.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.AleYLeo.ms_catalogo.dto.AuditRequest;
import com.AleYLeo.ms_catalogo.model.Categoria;
import com.AleYLeo.ms_catalogo.model.Producto;
import com.AleYLeo.ms_catalogo.repository.CategoriaRepository;
import com.AleYLeo.ms_catalogo.repository.ProductoRepository;

@Service
public class ProductoService {

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private RestTemplate restTemplate;

    private void auditar(String accion, String tabla, Long idUsuarioAuth) {
        try {
            String url = "http://ms-auditoria/api/auditoria";
            AuditRequest request = new AuditRequest(idUsuarioAuth, accion, tabla);
            restTemplate.postForEntity(url, request, String.class);
        } catch (Exception e) {
            System.err.println("Error al auditar: " + e.getMessage());
        }
    }

    public String guardar(Producto producto, Long idUsuarioAuth) {
        if (producto.getNombre() == null || producto.getNombre().trim().isEmpty()) {
            return "El nombre del producto es obligatorio";
        }
        if (producto.getMaterialesTecnica() == null || producto.getMaterialesTecnica().trim().isEmpty()) {
            return "Los materiales y técnica son obligatorios";
        }
        if (producto.getPrecio() == null || producto.getPrecio() <= 0) {
            return "El precio debe ser mayor a 0";
        }
        if (producto.getCategoria() == null || producto.getCategoria().getIdCategoria() == null) {
            return "La categoría es obligatoria";
        }

        Categoria categoria = categoriaRepository.findById(producto.getCategoria().getIdCategoria()).orElse(null);
        if (categoria == null) {
            return "La categoría con id " + producto.getCategoria().getIdCategoria() + " no existe";
        }
        producto.setCategoria(categoria);

        if (productoRepository.existsByNombre(producto.getNombre())) {
            return "El producto '" + producto.getNombre() + "' ya existe";
        }

        if (producto.getStock() == null) {
            producto.setStock(0);
        }
        if (producto.getActivo() == null) {
            producto.setActivo(true);
        }
        producto.setDisponible(producto.getStock() > 0);

        productoRepository.save(producto);
        auditar("Artesanía '" + producto.getNombre() + "' creada", "producto", idUsuarioAuth);
        return "Producto guardado exitosamente";
    }

    public List<Producto> obtenerTodos() {
        return productoRepository.findAll();
    }

    public Optional<Producto> obtenerPorId(Long id) {
        return productoRepository.findById(id);
    }

    public Optional<Producto> obtenerPorCodigoQr(String codigoQr) {
        return productoRepository.findByCodigoQr(codigoQr);
    }

    public List<Producto> listarPorCategoria(Integer idCategoria) {
        return productoRepository.findByCategoria_IdCategoria(idCategoria);
    }

    public List<Producto> buscarPorNombre(String nombre) {
        return productoRepository.findByNombreContainingIgnoreCase(nombre);
    }

    public String actualizar(Long id, Producto actualizado, Long idUsuarioAuth) {
        Producto existente = productoRepository.findById(id).orElse(null);
        if (existente == null) {
            return "Producto no encontrado";
        }

        if (actualizado.getNombre() != null && !actualizado.getNombre().equals(existente.getNombre())) {
            if (productoRepository.existsByNombre(actualizado.getNombre())) {
                return "Error: El nombre del producto ya está en uso";
            }
            existente.setNombre(actualizado.getNombre());
        }
        if (actualizado.getDescripcion() != null) {
            existente.setDescripcion(actualizado.getDescripcion());
        }
        if (actualizado.getMaterialesTecnica() != null) {
            existente.setMaterialesTecnica(actualizado.getMaterialesTecnica());
        }
        if (actualizado.getPrecio() != null && actualizado.getPrecio() > 0) {
            existente.setPrecio(actualizado.getPrecio());
        }
        if (actualizado.getStock() != null && actualizado.getStock() >= 0) {
            existente.setStock(actualizado.getStock());
            existente.setDisponible(actualizado.getStock() > 0);
        }
        if (actualizado.getImagenUrl() != null) {
            existente.setImagenUrl(actualizado.getImagenUrl());
        }
        if (actualizado.getCodigoQr() != null) {
            existente.setCodigoQr(actualizado.getCodigoQr());
        }
        if (actualizado.getCategoria() != null && actualizado.getCategoria().getIdCategoria() != null) {
            Categoria cat = categoriaRepository.findById(actualizado.getCategoria().getIdCategoria()).orElse(null);
            if (cat == null) {
                return "La categoría con id " + actualizado.getCategoria().getIdCategoria() + " no existe";
            }
            existente.setCategoria(cat);
        }

        productoRepository.save(existente);
        auditar("Artesanía '" + existente.getNombre() + "' actualizada", "producto", idUsuarioAuth);
        return "Producto actualizado exitosamente";
    }

    public String descontarStock(Long idProducto, Integer cantidad) {
        Producto prod = productoRepository.findById(idProducto).orElse(null);
        if (prod == null) {
            return "Producto no encontrado";
        }
        if (Boolean.FALSE.equals(prod.getActivo())) {
            return "El producto '" + prod.getNombre() + "' está desactivado";
        }
        if (prod.getStock() < cantidad) {
            return "Stock insuficiente para '" + prod.getNombre() + "'. Disponible: " + prod.getStock();
        }
        prod.setStock(prod.getStock() - cantidad);
        prod.setDisponible(prod.getStock() > 0);
        productoRepository.save(prod);
        return "Stock descontado exitosamente";
    }

    public String cambiarActivo(Long id, boolean activo, Long idUsuarioAuth) {
        Producto prod = productoRepository.findById(id).orElse(null);
        if (prod == null) {
            return "Producto no encontrado";
        }
        prod.setActivo(activo);
        productoRepository.save(prod);
        auditar("Artesanía '" + prod.getNombre() + "' " + (activo ? "reactivada" : "desactivada"),
                "producto", idUsuarioAuth);
        return activo ? "Producto reactivado" : "Producto desactivado";
    }

    public boolean eliminar(Long id, Long idUsuarioAuth) {
        Producto prod = productoRepository.findById(id).orElse(null);
        if (prod == null) {
            return false;
        }
        productoRepository.delete(prod);
        auditar("Artesanía '" + prod.getNombre() + "' eliminada", "producto", idUsuarioAuth);
        return true;
    }
}