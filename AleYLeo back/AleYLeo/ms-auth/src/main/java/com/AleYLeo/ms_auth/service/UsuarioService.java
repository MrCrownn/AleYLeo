package com.AleYLeo.ms_auth.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.AleYLeo.ms_auth.dto.AuditRequest;
import com.AleYLeo.ms_auth.dto.UsuarioResponse;
import com.AleYLeo.ms_auth.model.Rol;
import com.AleYLeo.ms_auth.model.Usuario;
import com.AleYLeo.ms_auth.repository.RolRepository;
import com.AleYLeo.ms_auth.repository.UsuarioRepository;

@Service
public class UsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private RolRepository rolRepository;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private void auditar(Long idUsuario, String accion, String tabla) {
        try {
            String url = "http://ms-auditoria/api/auditoria";
            AuditRequest request = new AuditRequest(idUsuario, accion, tabla);
            restTemplate.postForEntity(url, request, String.class);
        } catch (Exception e) {
            System.err.println("Error al auditar: " + e.getMessage());
        }
    }

    public boolean existeUsuario(String username) {
        return usuarioRepository.existsByUsername(username);
    }

    public boolean existeEmail(String email) {
        return usuarioRepository.existsByEmail(email);
    }

    public String registrarUsuario(Usuario usuario) {
        Rol rolCliente = rolRepository.findByNombre("Cliente").orElse(null);
        if(rolCliente==null){
            return "Error: El rol cliente no está configurado";
        }
        if (usuario.getDireccionEnvio() == null || usuario.getDireccionEnvio().trim().isEmpty()) {
            return "Error: La dirección de envío es obligatoria";
        }
        if (existeUsuario(usuario.getUsername())) {
            return "Error: El nombre de usuario ocupado";
        }
        if (existeEmail(usuario.getEmail())) {
            return "Error: Correo electrónico ocupado";
        }

        usuario.setRol(rolCliente);
        if (usuario.getEstadoCuenta() == null) {
            usuario.setEstadoCuenta(Usuario.EstadoCuenta.ACTIVO);
        }
        usuario.setPassword_hash(passwordEncoder.encode(usuario.getPassword_hash()));
        usuarioRepository.save(usuario);
        auditar(usuario.getId(), "Usuario registrado: " + usuario.getUsername(), "usuario");
        return "Usuario registrado exitosamente";
    }

    public UsuarioResponse obtenerUsuarioResponse(Long id) {
        Optional<Usuario> opt = usuarioRepository.findById(id);
        if (opt.isPresent()) {
            Usuario u = opt.get();
            String estado = u.getEstadoCuenta().name();
            String rolNombre = (u.getRol() != null) ? u.getRol().getNombre() : null;
            return new UsuarioResponse(u.getId(), u.getNombre(), u.getUsername(), u.getEmail(),
                    u.getDireccionEnvio(), u.getTelefono(), estado, rolNombre);
        }
        return null;
    }

    public List<UsuarioResponse> obtenerTodosResponse() {
        List<Usuario> usuarios = usuarioRepository.findAll();
        List<UsuarioResponse> resultado = new ArrayList<>();
        for (Usuario u : usuarios) {
            String estado = u.getEstadoCuenta().name();
            String rolNombre = (u.getRol() != null) ? u.getRol().getNombre() : null;
            resultado.add(new UsuarioResponse(u.getId(), u.getNombre(), u.getUsername(), u.getEmail(),
                    u.getDireccionEnvio(), u.getTelefono(), estado, rolNombre));
        }
        return resultado;
    }

    public Usuario obtenerPorUsernameOEmail(String identificador) {
        Usuario usuario = usuarioRepository.findByUsername(identificador);
        if (usuario == null) {
            usuario = usuarioRepository.findByEmail(identificador);
        }
        return usuario;
    }

    public boolean eliminarUsuario(Long id) {
        if (usuarioRepository.existsById(id)) {
            usuarioRepository.deleteById(id);
            auditar(id, "Usuario eliminado", "usuario");
            return true;
        }
        return false;
    }

    public String cambiarEstado(Long id, Usuario.EstadoCuenta estado, Long idUsuarioAuth) {
        Usuario u = usuarioRepository.findById(id).orElse(null);
        if (u == null) {
            return "Usuario no encontrado";
        }

        if (idUsuarioAuth != null && idUsuarioAuth.equals(id)
                && estado == Usuario.EstadoCuenta.INACTIVO) {
            return "No se puede desactivar tu propia cuenta";
        }

        if (estado == Usuario.EstadoCuenta.INACTIVO
                && u.getRol() != null
                && "Admin".equalsIgnoreCase(u.getRol().getNombre())) {
            long adminsActivos = usuarioRepository.countByRol_NombreAndEstadoCuenta(
                    u.getRol().getNombre(), Usuario.EstadoCuenta.ACTIVO);
            if (adminsActivos <= 1) {
                return "No se puede desactivar: debe quedar al menos un administrador activo";
            }
        }

        u.setEstadoCuenta(estado);
        usuarioRepository.save(u);
        auditar(id, "Usuario " + (estado == Usuario.EstadoCuenta.ACTIVO ? "habilitado" : "deshabilitado")
                + ": " + u.getUsername(), "usuario");
        return estado == Usuario.EstadoCuenta.ACTIVO ? "Usuario habilitado" : "Usuario deshabilitado";
    }
    public UsuarioResponse actualizar(Long id, Usuario datos) {
        Usuario u = usuarioRepository.findById(id).orElse(null);
        if (u == null) return null;

        if (datos.getNombre() != null) {
            u.setNombre(datos.getNombre().trim());
        }

        if (datos.getEmail() != null && !datos.getEmail().isBlank()
                && !datos.getEmail().equalsIgnoreCase(u.getEmail())) {

            if (usuarioRepository.existsByEmail(datos.getEmail())) {
                throw new IllegalArgumentException("Ese correo ya está registrado.");
            }
            u.setEmail(datos.getEmail().trim());
        }

        if (datos.getDireccionEnvio() != null && !datos.getDireccionEnvio().isBlank()) {
            u.setDireccionEnvio(datos.getDireccionEnvio().trim());
        }

        if (datos.getTelefono() != null) {
            u.setTelefono(datos.getTelefono().trim());
        }

        if (datos.getPassword_hash() != null && !datos.getPassword_hash().isBlank()) {
            u.setPassword_hash(passwordEncoder.encode(datos.getPassword_hash()));
        }

        usuarioRepository.save(u);
        auditar(id, "Usuario actualizado: " + u.getUsername(), "usuario");

        String estado = u.getEstadoCuenta() != null ? u.getEstadoCuenta().name() : "";
        String rolNombre = u.getRol() != null ? u.getRol().getNombre() : null;

        return new UsuarioResponse(
                u.getId(),
                u.getNombre(),
                u.getUsername(),
                u.getEmail(),
                u.getDireccionEnvio(),
                u.getTelefono(),
                estado,
                rolNombre
        );
    }
}