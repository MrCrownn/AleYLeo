package com.AleYLeo.ms_pedidos.config;

import java.time.LocalDateTime;
import java.util.Arrays;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.AleYLeo.ms_pedidos.model.DetalleSolicitud;
import com.AleYLeo.ms_pedidos.model.SolicitudPedido;
import com.AleYLeo.ms_pedidos.repository.SolicitudPedidoRepository;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private SolicitudPedidoRepository solicitudRepository;

    @Override
    public void run(String... args) {
        if (solicitudRepository.count() > 0) {
            return;
        }

        LocalDateTime ahora = LocalDateTime.now();
        String direccion = "Av. Vicuña Mackenna 4917, San Joaquín";

        crear(2L, "Camila Rojas", "cliente@duoc.cl", direccion,
                SolicitudPedido.EstadoSolicitud.FINALIZADA, ahora.minusDays(12),
                detalle(3L, "Manta de telar", 1, 59990),
                detalle(2L, "Tazón esmaltado", 2, 9990));

        crear(2L, "Camila Rojas", "cliente@duoc.cl", direccion,
                SolicitudPedido.EstadoSolicitud.EN_PREPARACION, ahora.minusDays(4),
                detalle(7L, "Canasto de mimbre", 1, 21990));

        crear(2L, "Camila Rojas", "cliente@duoc.cl", direccion,
                SolicitudPedido.EstadoSolicitud.RECIBIDA, ahora.minusDays(1),
                detalle(8L, "Aretes de plata", 1, 27990),
                detalle(2L, "Tazón esmaltado", 1, 9990));

        crear(2L, "Camila Rojas", "cliente@duoc.cl", direccion,
                SolicitudPedido.EstadoSolicitud.GENERADA, ahora.minusHours(3),
                detalle(2L, "Tazón esmaltado", 1, 9990));
    }

    private DetalleSolicitud detalle(Long idProducto, String nombre, Integer cantidad, Integer precioUnitario) {
        DetalleSolicitud detalle = new DetalleSolicitud();
        detalle.setIdProducto(idProducto);
        detalle.setNombreProducto(nombre);
        detalle.setCantidad(cantidad);
        detalle.setPrecioUnitario(precioUnitario);
        detalle.setSubtotal(precioUnitario * cantidad);
        return detalle;
    }

    private void crear(Long idUsuario, String clienteNombre, String clienteMail, String direccion,
                       SolicitudPedido.EstadoSolicitud estado, LocalDateTime fecha,
                       DetalleSolicitud... detalles) {
        SolicitudPedido solicitud = new SolicitudPedido();
        solicitud.setIdUsuario(idUsuario);
        solicitud.setClienteNombre(clienteNombre);
        solicitud.setClienteMail(clienteMail);
        solicitud.setFechaSolicitud(fecha);
        solicitud.setEstado(estado);
        solicitud.setDireccionDespacho(direccion);
        solicitud.setMetodoPagoSimulado("TARJETA_DEBITO");

        int total = 0;
        for (DetalleSolicitud detalle : detalles) {
            detalle.setSolicitud(solicitud);
            total += detalle.getSubtotal();
        }
        solicitud.setDetalles(Arrays.asList(detalles));
        solicitud.setTotal(total);

        solicitudRepository.save(solicitud);
    }
}
