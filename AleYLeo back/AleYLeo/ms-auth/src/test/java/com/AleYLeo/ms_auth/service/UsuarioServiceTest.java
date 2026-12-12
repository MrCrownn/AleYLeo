package com.AleYLeo.ms_auth.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.client.RestTemplate;

import com.AleYLeo.ms_auth.model.Rol;
import com.AleYLeo.ms_auth.model.Usuario;
import com.AleYLeo.ms_auth.repository.RolRepository;
import com.AleYLeo.ms_auth.repository.UsuarioRepository;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private RolRepository rolRepository;

    @Mock
    private RestTemplate restTemplate;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UsuarioService service;

    private Rol rolCliente;
    private Usuario usuario;

    @BeforeEach
    void setUp() {
        rolCliente = new Rol();
        rolCliente.setId(2);
        rolCliente.setNombre("Cliente");

        usuario = new Usuario();
        usuario.setId(1L);
        usuario.setUsername("cliente1");
        usuario.setEmail("cliente1@duoc.cl");
        usuario.setPassword_hash("123456");
        usuario.setDireccionEnvio("Av. Vicuña Mackenna 4917");
        usuario.setRol(rolCliente);
    }

    @Test
    void registrar_exito() {
        when(rolRepository.findById(2)).thenReturn(Optional.of(rolCliente));
        when(usuarioRepository.existsByUsername("cliente1")).thenReturn(false);
        when(usuarioRepository.existsByEmail("cliente1@duoc.cl")).thenReturn(false);
        when(passwordEncoder.encode("123456")).thenReturn("hash123");
        when(usuarioRepository.save(any(Usuario.class))).thenReturn(usuario);

        String resultado = service.registrarUsuario(usuario);

        assertEquals("Usuario registrado exitosamente", resultado);
        assertEquals("hash123", usuario.getPassword_hash());
    }
}