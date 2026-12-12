package com.AleYLeo.ms_pedidos.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;

@Entity
@Table(name = "solicitud_pedido")
public class SolicitudPedido {

    public enum EstadoSolicitud {
        GENERADA, RECIBIDA, EN_PREPARACION, FINALIZADA, CANCELADA
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idSolicitud;

    @Column(nullable = false)
    private Long idUsuario;

    private String clienteNombre;

    private String clienteMail;

    private LocalDateTime fechaSolicitud;

    @Enumerated(EnumType.STRING)
    private EstadoSolicitud estado = EstadoSolicitud.GENERADA;

    @Column(nullable = false)
    private String direccionDespacho;

    @Column(nullable = false)
    private String metodoPagoSimulado;

    @Column(nullable = false)
    private Integer total;

    @JsonManagedReference
    @OneToMany(mappedBy = "solicitud", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DetalleSolicitud> detalles = new ArrayList<>();

    public SolicitudPedido() {
        this.clienteNombre = "";
        this.clienteMail = "";
        this.direccionDespacho = "";
        this.metodoPagoSimulado = "TARJETA_DEBITO";
        this.total = 0;
    }

    public Long getIdSolicitud() { return idSolicitud; }
    public void setIdSolicitud(Long idSolicitud) { this.idSolicitud = idSolicitud; }

    public Long getIdUsuario() { return idUsuario; }
    public void setIdUsuario(Long idUsuario) { this.idUsuario = idUsuario; }

    public String getClienteNombre() { return clienteNombre; }
    public void setClienteNombre(String clienteNombre) { this.clienteNombre = clienteNombre; }

    public String getClienteMail() { return clienteMail; }
    public void setClienteMail(String clienteMail) { this.clienteMail = clienteMail; }

    public LocalDateTime getFechaSolicitud() { return fechaSolicitud; }
    public void setFechaSolicitud(LocalDateTime fechaSolicitud) { this.fechaSolicitud = fechaSolicitud; }

    public EstadoSolicitud getEstado() { return estado; }
    public void setEstado(EstadoSolicitud estado) { this.estado = estado; }

    public String getDireccionDespacho() { return direccionDespacho; }
    public void setDireccionDespacho(String direccionDespacho) { this.direccionDespacho = direccionDespacho; }

    public String getMetodoPagoSimulado() { return metodoPagoSimulado; }
    public void setMetodoPagoSimulado(String metodoPagoSimulado) { this.metodoPagoSimulado = metodoPagoSimulado; }

    public Integer getTotal() { return total; }
    public void setTotal(Integer total) { this.total = total; }

    public List<DetalleSolicitud> getDetalles() { return detalles; }
    public void setDetalles(List<DetalleSolicitud> detalles) { this.detalles = detalles; }
}