package com.AleYLeo.ms_pedidos.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.AleYLeo.ms_pedidos.model.SolicitudPedido;
import com.AleYLeo.ms_pedidos.service.SolicitudPedidoService;

@RestController
@RequestMapping("/api/solicitudes")
public class SolicitudPedidosController {

    @Autowired
    private SolicitudPedidoService solicitudService;

    @PostMapping
    public ResponseEntity<?> crear(@RequestBody SolicitudPedido solicitud,
                                   @RequestHeader(value = "X-User-Id", required = false) Long userId) {
        String respuesta = solicitudService.crearSolicitud(solicitud, userId);
        if (respuesta.equals("Solicitud generada exitosamente")) {
            return ResponseEntity.status(HttpStatus.CREATED).body(respuesta);
        }
        return ResponseEntity.status(HttpStatus.CONFLICT).body(respuesta);
    }

    @GetMapping
    public List<SolicitudPedido> obtenerTodas() {
        return solicitudService.obtenerTodas();
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> obtenerPorId(@PathVariable Long id) {
        Optional<SolicitudPedido> sol = solicitudService.obtenerPorId(id);
        if (sol.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Solicitud no encontrada");
        }
        return ResponseEntity.ok(sol.get());
    }

    @GetMapping("/usuario/{idUsuario}")
    public List<SolicitudPedido> obtenerPorUsuario(@PathVariable Long idUsuario) {
        return solicitudService.obtenerPorUsuario(idUsuario);
    }

    @PutMapping("/{id}/estado")
    public ResponseEntity<?> cambiarEstado(@PathVariable Long id,
                                           @RequestParam SolicitudPedido.EstadoSolicitud estado,
                                           @RequestHeader(value = "X-User-Id", required = false) Long userId) {
        String resultado = solicitudService.actualizarEstado(id, estado, userId);
        if (resultado.equals("Solicitud no encontrada")) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(resultado);
        }
        return ResponseEntity.ok(resultado);
    }
}