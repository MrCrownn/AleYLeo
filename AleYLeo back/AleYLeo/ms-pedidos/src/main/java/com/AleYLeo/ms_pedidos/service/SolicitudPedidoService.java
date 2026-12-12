package com.AleYLeo.ms_pedidos.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.AleYLeo.ms_pedidos.dto.AuditRequest;
import com.AleYLeo.ms_pedidos.model.DetalleSolicitud;
import com.AleYLeo.ms_pedidos.model.SolicitudPedido;
import com.AleYLeo.ms_pedidos.repository.SolicitudPedidoRepository;

@Service
public class SolicitudPedidoService {

    @Autowired
    private SolicitudPedidoRepository solicitudRepository;

    @Autowired
    private RestTemplate restTemplate;

    private void auditar(String accion, String tabla, Long idUsuarioAuth) {
        try {
            String url = "http://ms-auditoria/api/auditoria";
            AuditRequest request = new AuditRequest(idUsuarioAuth, accion, tabla);
            restTemplate.postForEntity(url, request, String.class);
        } catch (Exception e) {
            System.err.println("Error al auditar: " + e.getMessage());
        }
    }

    public String crearSolicitud(SolicitudPedido solicitud, Long idUsuarioAuth) {
        if (solicitud.getDireccionDespacho() == null || solicitud.getDireccionDespacho().trim().isEmpty()) {
            return "La dirección de despacho es obligatoria";
        }
        if (solicitud.getDetalles() == null || solicitud.getDetalles().isEmpty()) {
            return "La solicitud debe contener al menos una artesanía";
        }

        Long usuarioFinal = (idUsuarioAuth != null) ? idUsuarioAuth : solicitud.getIdUsuario();
        solicitud.setIdUsuario(usuarioFinal);
        solicitud.setFechaSolicitud(LocalDateTime.now());
        solicitud.setEstado(SolicitudPedido.EstadoSolicitud.GENERADA);

        int sumaTotal = 0;

        for (DetalleSolicitud item : solicitud.getDetalles()) {
            // Descontar stock en ms-catalogo
            try {
                String urlStock = "http://ms-catalogo/api/productos/" + item.getIdProducto()
                        + "/descontar-stock?cantidad=" + item.getCantidad();
                restTemplate.put(urlStock, null);
            } catch (Exception e) {
                return "Error de stock en catálogo para producto ID " + item.getIdProducto() + ": " + e.getMessage();
            }

            int sub = item.getPrecioUnitario() * item.getCantidad();
            item.setSubtotal(sub);
            item.setSolicitud(solicitud);
            sumaTotal += sub;
        }

        solicitud.setTotal(sumaTotal);
        SolicitudPedido guardada = solicitudRepository.save(solicitud);
        auditar("Solicitud de compra #" + guardada.getIdSolicitud() + " generada por $" + sumaTotal, "solicitud_pedido", usuarioFinal);
        return "Solicitud generada exitosamente";
    }

    public List<SolicitudPedido> obtenerTodas() {
        return solicitudRepository.findAll();
    }

    public Optional<SolicitudPedido> obtenerPorId(Long id) {
        return solicitudRepository.findById(id);
    }

    public List<SolicitudPedido> obtenerPorUsuario(Long idUsuario) {
        return solicitudRepository.findByIdUsuarioOrderByFechaSolicitudDesc(idUsuario);
    }

    public String actualizarEstado(Long idSolicitud, SolicitudPedido.EstadoSolicitud nuevoEstado, Long idUsuarioAuth) {
        SolicitudPedido existente = solicitudRepository.findById(idSolicitud).orElse(null);
        if (existente == null) {
            return "Solicitud no encontrada";
        }
        existente.setEstado(nuevoEstado);
        solicitudRepository.save(existente);
        auditar("Solicitud #" + idSolicitud + " cambió a estado " + nuevoEstado.name(), "solicitud_pedido", idUsuarioAuth);
        return "Estado de solicitud actualizado a " + nuevoEstado.name();
    }
}