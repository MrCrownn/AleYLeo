package com.AleYLeo.ms_catalogo.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.AleYLeo.ms_catalogo.model.Categoria;
import com.AleYLeo.ms_catalogo.service.CategoriaService;
import io.swagger.v3.oas.annotations.Parameter;

@RestController
@RequestMapping("/api/categorias")
public class CategoriaController {

    @Autowired
    private CategoriaService categoriaService;

    @PostMapping
    public ResponseEntity<?> crear(@RequestBody Categoria categoria,
                                   @Parameter(hidden = true) @RequestHeader(value = "X-User-Id", required = false) Long userId) {
        String respuesta = categoriaService.guardar(categoria, userId);
        if (respuesta.equals("Categoría guardada exitosamente")) {
            return ResponseEntity.status(HttpStatus.CREATED).body(respuesta);
        }
        return ResponseEntity.status(HttpStatus.CONFLICT).body(respuesta);
    }

    @GetMapping
    public List<Categoria> obtenerTodas() {
        return categoriaService.obtenerTodas();
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> obtenerPorId(@PathVariable Integer id) {
        Optional<Categoria> cat = categoriaService.obtenerPorId(id);
        if (cat.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Categoría no encontrada");
        }
        return ResponseEntity.ok(cat.get());
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(@PathVariable Integer id, @RequestBody Categoria categoria,
                                        @Parameter(hidden = true) @RequestHeader(value = "X-User-Id", required = false) Long userId) {
        String resultado = categoriaService.actualizar(id, categoria, userId);
        if (resultado.equals("Categoría no encontrada")) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(resultado);
        }
        if (resultado.equals("Categoría actualizada exitosamente")) {
            return ResponseEntity.ok(resultado);
        }
        return ResponseEntity.status(HttpStatus.CONFLICT).body(resultado);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable Integer id,
                                      @Parameter(hidden = true) @RequestHeader(value = "X-User-Id", required = false) Long userId) {
        try {
            if (categoriaService.eliminar(id, userId)) {
                return ResponseEntity.ok("Categoría eliminada exitosamente");
            }
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Categoría no encontrada");
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("No se puede eliminar: la categoría tiene productos asociados.");
        }
    }
}