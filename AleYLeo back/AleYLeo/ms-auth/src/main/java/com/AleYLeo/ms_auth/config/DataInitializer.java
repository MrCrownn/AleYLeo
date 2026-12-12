package com.AleYLeo.ms_auth.config;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.AleYLeo.ms_auth.model.Permiso;
import com.AleYLeo.ms_auth.model.Rol;
import com.AleYLeo.ms_auth.model.Usuario;
import com.AleYLeo.ms_auth.repository.PermisoRepository;
import com.AleYLeo.ms_auth.repository.RolRepository;
import com.AleYLeo.ms_auth.repository.UsuarioRepository;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private RolRepository rolRepository;

    @Autowired
    private PermisoRepository permisoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (rolRepository.count() == 0) {
            crearRoles();
        }
        if (permisoRepository.count() == 0) {
            crearPermisos();
        }
        if (usuarioRepository.count() == 0) {
            crearUsuariosFicticios();
        }
        actualizarNombresDemo();
    }

    private void actualizarNombresDemo() {
        Usuario admin = usuarioRepository.findByUsername("alejandra");
        if (admin != null && (admin.getNombre() == null || admin.getNombre().isBlank())) {
            admin.setNombre("Alejandra Rojas");
            usuarioRepository.save(admin);
        }

        Usuario cliente = usuarioRepository.findByUsername("cliente");
        if (cliente != null && (cliente.getNombre() == null || cliente.getNombre().isBlank())) {
            cliente.setNombre("Camila Rojas");
            usuarioRepository.save(cliente);
        }
    }

    private void crearRoles() {
        Rol admin = new Rol();
        admin.setNombre("Admin");
        rolRepository.save(admin);

        Rol cliente = new Rol();
        cliente.setNombre("Cliente");
        rolRepository.save(cliente);
    }

    private void crearPermisos() {
        List<Permiso> todos = Arrays.asList(
            new Permiso("PRODUCTO_CREAR", "Crear artesanías en el catálogo"),
            new Permiso("PRODUCTO_EDITAR", "Editar artesanías y stock"),
            new Permiso("PRODUCTO_ELIMINAR", "Eliminar artesanías"),
            new Permiso("PRODUCTO_LISTAR", "Ver catálogo de artesanías"),
            new Permiso("CATEGORIA_GESTIONAR", "Crear y editar categorías"),
            new Permiso("PEDIDO_CREAR", "Generar solicitud de compra"),
            new Permiso("PEDIDO_ACTUALIZAR_ESTADO", "Cambiar estado de solicitud (Recibida, En Preparación, Finalizada)")
        );
        permisoRepository.saveAll(todos);

        Rol admin = rolRepository.findByNombre("Admin").orElse(null);
        if (admin != null) {
            admin.setPermisos(new HashSet<>(todos));
            rolRepository.save(admin);
        }
    }

    private void crearUsuariosFicticios() {
        Rol rolAdmin = rolRepository.findByNombre("Admin").orElse(null);
        Rol rolCliente = rolRepository.findByNombre("Cliente").orElse(null);

        Usuario admin = new Usuario();
        admin.setNombre("Alejandra Rojas");
        admin.setUsername("alejandra");
        admin.setEmail("admin@AleYLeo.cl");
        admin.setPassword_hash(passwordEncoder.encode("admin123"));
        admin.setDireccionEnvio("Taller Artesanal Ale y Leo, Pomaire");
        admin.setTelefono("+56911112222");
        admin.setEstadoCuenta(Usuario.EstadoCuenta.ACTIVO);
        admin.setRol(rolAdmin);
        usuarioRepository.save(admin);

        Usuario cliente = new Usuario();
        cliente.setNombre("Camila Rojas");
        cliente.setUsername("cliente");
        cliente.setEmail("cliente@duoc.cl");
        cliente.setPassword_hash(passwordEncoder.encode("cliente123"));
        cliente.setDireccionEnvio("Av. Vicuña Mackenna 4917, San Joaquín");
        cliente.setTelefono("+56988887777");
        cliente.setEstadoCuenta(Usuario.EstadoCuenta.ACTIVO);
        cliente.setRol(rolCliente);
        usuarioRepository.save(cliente);
    }
}