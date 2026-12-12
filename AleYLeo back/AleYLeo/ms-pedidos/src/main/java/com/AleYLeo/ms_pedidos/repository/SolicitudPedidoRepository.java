package com.AleYLeo.ms_pedidos.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.AleYLeo.ms_pedidos.model.SolicitudPedido;

@Repository
public interface SolicitudPedidoRepository extends JpaRepository<SolicitudPedido, Long> {
    List<SolicitudPedido> findByIdUsuarioOrderByFechaSolicitudDesc(Long idUsuario);
    List<SolicitudPedido> findByEstado(SolicitudPedido.EstadoSolicitud estado);
}