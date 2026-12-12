package com.AleYLeo.ms_catalogo.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.AleYLeo.ms_catalogo.model.Producto;
import com.AleYLeo.ms_catalogo.service.ProductoService;
import io.swagger.v3.oas.annotations.Parameter;

@RestController
@RequestMapping("/api/productos")
public class ProductoController {

    @Autowired
    private ProductoService productoService;

    @PostMapping
    public ResponseEntity<?> crear(@RequestBody Producto producto,
                                   @Parameter(hidden = true) @RequestHeader(value = "X-User-Id", required = false) Long userId) {
        String respuesta = productoService.guardar(producto, userId);
        if (respuesta.equals("Producto guardado exitosamente")) {
            return ResponseEntity.status(HttpStatus.CREATED).body(respuesta);
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(respuesta);
    }

    @GetMapping
    public List<Producto> obtenerTodos(@RequestParam(required = false) Integer idCategoria) {
        if (idCategoria != null) {
            return productoService.listarPorCategoria(idCategoria);
        }
        return productoService.obtenerTodos();
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> obtenerPorId(@PathVariable Long id) {
        Optional<Producto> prod = productoService.obtenerPorId(id);
        if (prod.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Producto no encontrado");
        }
        return ResponseEntity.ok(prod.get());
    }

    @GetMapping("/qr/{codigoQr}")
    public ResponseEntity<?> obtenerPorQr(@PathVariable String codigoQr) {
        Optional<Producto> prod = productoService.obtenerPorCodigoQr(codigoQr);
        if (prod.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Artesanía no encontrada para el QR: " + codigoQr);
        }
        return ResponseEntity.ok(prod.get());
    }

    @GetMapping("/buscar")
    public List<Producto> buscarPorNombre(@RequestParam String nombre) {
        return productoService.buscarPorNombre(nombre);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(@PathVariable Long id, @RequestBody Producto producto,
                                        @Parameter(hidden = true) @RequestHeader(value = "X-User-Id", required = false) Long userId) {
        String resultado = productoService.actualizar(id, producto, userId);
        if (resultado.equals("Producto no encontrado")) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(resultado);
        }
        if (resultado.equals("Producto actualizado exitosamente")) {
            return ResponseEntity.ok(resultado);
        }
        return ResponseEntity.status(HttpStatus.CONFLICT).body(resultado);
    }

    @PutMapping("/{id}/activo")
    public ResponseEntity<?> cambiarActivo(@PathVariable Long id,
                                           @RequestParam boolean valor,
                                           @Parameter(hidden = true) @RequestHeader(value = "X-User-Id", required = false) Long userId) {
        String resultado = productoService.cambiarActivo(id, valor, userId);
        if (resultado.equals("Producto no encontrado")) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(resultado);
        }
        return ResponseEntity.ok(resultado);
    }

    @PutMapping("/{id}/descontar-stock")
    public ResponseEntity<?> descontarStock(@PathVariable Long id, @RequestParam Integer cantidad) {
        String resultado = productoService.descontarStock(id, cantidad);
        if (resultado.equals("Stock descontado exitosamente")) {
            return ResponseEntity.ok(resultado);
        }
        return ResponseEntity.status(HttpStatus.CONFLICT).body(resultado);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable Long id,
                                      @Parameter(hidden = true) @RequestHeader(value = "X-User-Id", required = false) Long userId) {
        if (productoService.eliminar(id, userId)) {
            return ResponseEntity.ok("Producto eliminado exitosamente");
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Producto no encontrado");
    }
}