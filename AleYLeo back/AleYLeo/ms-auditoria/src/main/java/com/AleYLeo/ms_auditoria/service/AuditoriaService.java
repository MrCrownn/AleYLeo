package com.AleYLeo.ms_auditoria.service;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import com.AleYLeo.ms_auditoria.model.AuditoriaSistema;
import com.AleYLeo.ms_auditoria.repository.AuditoriaRepository;

@Service
public class AuditoriaService {

    @Autowired
    private AuditoriaRepository auditoriaRepository;

    public AuditoriaSistema registrarLog(AuditoriaSistema auditoria) {
        auditoria.setFechaHora(LocalDateTime.now());
        return auditoriaRepository.save(auditoria);
    }

    public List<AuditoriaSistema> obtenerTodos() {
        return auditoriaRepository.findAll();
    }

    public List<AuditoriaSistema> obtenerUltimos(int limit) {
        int size = Math.max(1, Math.min(limit, 100));
        return auditoriaRepository.findAll(
                PageRequest.of(
                        0,
                        size,
                        Sort.by(Sort.Direction.DESC, "fechaHora", "idLog")
                )
        ).getContent();
    }

    public AuditoriaSistema obtenerPorId(Long id) {
        return auditoriaRepository.findById(id).orElse(null);
    }

    public List<AuditoriaSistema> obtenerPorUsuario(Long idUsuario) {
        return auditoriaRepository.findByIdUsuario(idUsuario);
    }

    public List<AuditoriaSistema> obtenerPorTabla(String tabla) {
        return auditoriaRepository.findByTablaAfectada(tabla);
    }

    public String eliminarLog(Long id) {
        if (auditoriaRepository.existsById(id)) {
            auditoriaRepository.deleteById(id);
            return "Log eliminado";
        }
        return "El log no existe";
    }
}