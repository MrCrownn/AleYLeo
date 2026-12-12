package com.AleYLeo.ms_auth.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.*;

import com.AleYLeo.ms_auth.dto.UsuarioResponse;
import com.AleYLeo.ms_auth.model.Usuario;
import com.AleYLeo.ms_auth.service.JwtService;
import com.AleYLeo.ms_auth.service.UsuarioService;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtService jwtService;

    @PostMapping("/registro")
    public ResponseEntity<?> registrar(@RequestBody Usuario usuario) {
        String respuesta = usuarioService.registrarUsuario(usuario);
        if (respuesta.equals("Usuario registrado exitosamente")) {
            return ResponseEntity.status(HttpStatus.CREATED).body(respuesta);
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(respuesta);
    }

    @GetMapping
    public List<UsuarioResponse> obtenerTodos() {
        return usuarioService.obtenerTodosResponse();
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> obtenerUsuario(@PathVariable Long id) {
        UsuarioResponse usuario = usuarioService.obtenerUsuarioResponse(id);
        if (usuario == null) {
            return ResponseEntity.status(404).body("Usuario no encontrado con id: " + id);
        }
        return ResponseEntity.ok(usuario);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarUsuario(@PathVariable Long id) {
        if (usuarioService.eliminarUsuario(id)) {
            return ResponseEntity.ok("Usuario eliminado");
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Usuario no encontrado con id: " + id);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Usuario loginData) {
        String autenticador = loginData.getUsername();
        if (autenticador == null || autenticador.isBlank()) {
            autenticador = loginData.getEmail();
        }
        if (autenticador == null || autenticador.isBlank()) {
            return ResponseEntity.badRequest().body("Debe proporcionar username o email");
        }

        try {
            authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(autenticador, loginData.getPassword_hash())
            );

            Usuario usuario = usuarioService.obtenerPorUsernameOEmail(autenticador);
            String token = jwtService.generarToken(usuario);

            Map<String, Object> response = new HashMap<>();
            response.put("token", token);
            response.put("id", usuario.getId());
            response.put("nombre", usuario.getNombre());
            response.put("username", usuario.getUsername());
            response.put("email", usuario.getEmail());
            response.put("direccionEnvio", usuario.getDireccionEnvio());
            response.put("telefono", usuario.getTelefono());
            response.put("rol", usuario.getRol().getNombre());

            return ResponseEntity.ok(response);
        } catch (DisabledException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Cuenta desactivada. Contacta al administrador.");
        } catch (Exception e) {
            return ResponseEntity.status(401).body("Usuario o contraseña incorrectos");
        }
    }
    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(@PathVariable Long id, @RequestBody Usuario datos) {
        try {
            UsuarioResponse actualizado = usuarioService.actualizar(id, datos);
            if (actualizado == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Usuario no encontrado");
            }
            return ResponseEntity.ok(actualizado);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }
    }

    @PutMapping("/{id}/estado")
    public ResponseEntity<?> cambiarEstado(@PathVariable Long id,
                                           @RequestParam Usuario.EstadoCuenta valor,
                                           @RequestHeader(value = "X-User-Id", required = false) Long userId) {
        String resultado = usuarioService.cambiarEstado(id, valor, userId);
        if (resultado.equals("Usuario no encontrado")) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(resultado);
        }
        if (resultado.startsWith("No se puede")) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(resultado);
        }
        return ResponseEntity.ok(resultado);
    }
}