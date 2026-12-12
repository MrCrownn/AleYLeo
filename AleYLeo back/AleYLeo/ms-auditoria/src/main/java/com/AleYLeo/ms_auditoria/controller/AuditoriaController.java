package com.AleYLeo.ms_auditoria.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.AleYLeo.ms_auditoria.model.AuditoriaSistema;
import com.AleYLeo.ms_auditoria.service.AuditoriaService;

@RestController
@RequestMapping("/api/auditoria")
public class AuditoriaController {

    @Autowired
    private AuditoriaService auditoriaService;

    @PostMapping
    public ResponseEntity<?> registrarLog(@RequestBody AuditoriaSistema auditoria) {
        return ResponseEntity.ok(auditoriaService.registrarLog(auditoria));
    }

    @GetMapping
    public List<AuditoriaSistema> obtenerTodos() {
        return auditoriaService.obtenerTodos();
    }

    @GetMapping("/ultimos")
    public List<AuditoriaSistema> obtenerUltimos(
            @RequestParam(defaultValue = "30") int limit) {
        return auditoriaService.obtenerUltimos(limit);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> obtenerPorId(@PathVariable Long id) {
        AuditoriaSistema log = auditoriaService.obtenerPorId(id);
        if (log == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Log no encontrado");
        }
        return ResponseEntity.ok(log);
    }

    @GetMapping("/usuario/{idUsuario}")
    public List<AuditoriaSistema> obtenerPorUsuario(@PathVariable Long idUsuario) {
        return auditoriaService.obtenerPorUsuario(idUsuario);
    }

    @GetMapping("/tabla/{tabla}")
    public List<AuditoriaSistema> obtenerPorTabla(@PathVariable String tabla) {
        return auditoriaService.obtenerPorTabla(tabla);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarLog(@PathVariable Long id) {
        String respuesta = auditoriaService.eliminarLog(id);
        if (respuesta.equals("El log no existe")) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(respuesta);
        }
        return ResponseEntity.ok(respuesta);
    }
}