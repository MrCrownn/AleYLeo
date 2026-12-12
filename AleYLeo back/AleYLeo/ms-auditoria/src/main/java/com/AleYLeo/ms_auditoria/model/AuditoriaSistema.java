package com.AleYLeo.ms_auditoria.model;

import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
@Table(name = "auditoria_sistema")
public class AuditoriaSistema {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idLog;

    private Long idUsuario;
    private String descripcionAccion;
    private String tablaAfectada;
    private LocalDateTime fechaHora;

    public AuditoriaSistema() {}

    public Long getIdLog() { return idLog; }
    public void setIdLog(Long idLog) { this.idLog = idLog; }

    public Long getIdUsuario() { return idUsuario; }
    public void setIdUsuario(Long idUsuario) { this.idUsuario = idUsuario; }

    public String getDescripcionAccion() { return descripcionAccion; }
    public void setDescripcionAccion(String descripcionAccion) { this.descripcionAccion = descripcionAccion; }

    public String getTablaAfectada() { return tablaAfectada; }
    public void setTablaAfectada(String tablaAfectada) { this.tablaAfectada = tablaAfectada; }

    public LocalDateTime getFechaHora() { return fechaHora; }
    public void setFechaHora(LocalDateTime fechaHora) { this.fechaHora = fechaHora; }
}