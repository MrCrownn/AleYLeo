package com.AleYLeo.ms_auth.dto;

public class UsuarioResponse {
    private Long id;
    private String nombre;
    private String username;
    private String email;
    private String direccionEnvio;
    private String telefono;
    private String estadoCuenta;
    private String rolNombre;

    public UsuarioResponse(Long id, String nombre, String username, String email, String direccionEnvio,
                           String telefono, String estadoCuenta, String rolNombre) {
        this.id = id;
        this.nombre = nombre;
        this.username = username;
        this.email = email;
        this.direccionEnvio = direccionEnvio;
        this.telefono = telefono;
        this.estadoCuenta = estadoCuenta;
        this.rolNombre = rolNombre;
    }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public String getDireccionEnvio() { return direccionEnvio; }
    public String getTelefono() { return telefono; }
    public String getEstadoCuenta() { return estadoCuenta; }
    public String getRolNombre() { return rolNombre; }
}