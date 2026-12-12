package com.AleYLeo.ms_catalogo.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.AleYLeo.ms_catalogo.dto.AuditRequest;
import com.AleYLeo.ms_catalogo.model.Categoria;
import com.AleYLeo.ms_catalogo.repository.CategoriaRepository;
import com.AleYLeo.ms_catalogo.repository.ProductoRepository;

@Service
public class CategoriaService {

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private ProductoRepository productoRepository;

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

    public String guardar(Categoria categoria, Long idUsuarioAuth) {
        if (categoria.getNombre() == null || categoria.getNombre().trim().isEmpty()) {
            return "El nombre de la categoría es obligatorio";
        }
        if (categoriaRepository.existsByNombre(categoria.getNombre())) {
            return "La categoría '" + categoria.getNombre() + "' ya existe";
        }
        categoriaRepository.save(categoria);
        auditar("Categoría '" + categoria.getNombre() + "' creada", "categoria", idUsuarioAuth);
        return "Categoría guardada exitosamente";
    }

    public List<Categoria> obtenerTodas() {
        return categoriaRepository.findAll();
    }

    public Optional<Categoria> obtenerPorId(Integer id) {
        return categoriaRepository.findById(id);
    }

    public String actualizar(Integer id, Categoria categoriaActualizada, Long idUsuarioAuth) {
        Categoria existente = categoriaRepository.findById(id).orElse(null);
        if (existente == null) {
            return "Categoría no encontrada";
        }
        if (categoriaActualizada.getNombre() != null && !categoriaActualizada.getNombre().equals(existente.getNombre())) {
            if (categoriaRepository.existsByNombre(categoriaActualizada.getNombre())) {
                return "Error: El nombre de la categoría ya está en uso";
            }
            existente.setNombre(categoriaActualizada.getNombre());
        }
        if (categoriaActualizada.getDescripcion() != null) {
            existente.setDescripcion(categoriaActualizada.getDescripcion());
        }
        if (categoriaActualizada.getImagenUrl() != null) {
            existente.setImagenUrl(categoriaActualizada.getImagenUrl());
        }
        categoriaRepository.save(existente);
        auditar("Categoría '" + existente.getNombre() + "' actualizada", "categoria", idUsuarioAuth);
        return "Categoría actualizada exitosamente";
    }

    public boolean eliminar(Integer id, Long idUsuarioAuth) {
        Categoria existente = categoriaRepository.findById(id).orElse(null);
        if (existente == null) {
            return false;
        }
        if (!productoRepository.findByCategoria_IdCategoria(id).isEmpty()) {
            throw new IllegalStateException(
                "No se puede eliminar: la categoría tiene productos asociados."
            );
        }
        categoriaRepository.delete(existente);
        auditar("Categoría '" + existente.getNombre() + "' eliminada", "categoria", idUsuarioAuth);
        return true;
    }
}