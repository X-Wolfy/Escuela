package com.luis.escuela.services.calificaciones;

import com.luis.escuela.dto.calificaciones.CalificacionRequest;
import com.luis.escuela.dto.calificaciones.CalificacionResponse;
import com.luis.escuela.entities.Calificacion;
import com.luis.escuela.exceptions.RecursoNoEncontradoException;
import com.luis.escuela.mappers.CalificacionMapper;
import com.luis.escuela.repositories.CalificacionRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@AllArgsConstructor
@Transactional
@Slf4j
public class CalificacionServiceImpl implements  CalificacionService {
    private final CalificacionRepository calificacionRepository;
    private final CalificacionMapper calificacionMapper;

    @Override
    @Transactional(readOnly = true)
    public List<CalificacionResponse> listar() {
        log.info("Listado de todos las calificaciones solicitadas");
        return calificacionRepository.findAll().stream()
                .map(calificacionMapper::entityToResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CalificacionResponse obtenerPorId(Long id) {
        return calificacionMapper.entityToResponse(obtenerCalificacionOException(id));
    }

    @Override
    public CalificacionResponse registrar(CalificacionRequest request) {
        log.info("registrando nueva Calificación");
        validarDatos(request.idInscripcion());
        Calificacion calificacion = calificacionMapper.requestToEntity(request);

        calificacionRepository.save(calificacion);
        log.info("Nueva calificación registrada");
        return calificacionMapper.entityToResponse(calificacion);
    }

    @Override
    public CalificacionResponse actualizar(CalificacionRequest request, Long id) {
        log.info("Actualizando calificación con id: {}", id);
        Calificacion calificacion = obtenerCalificacionOException(id);

        if(!calificacion.getInscripcion().getId().equals(request.idInscripcion())) {
            validarDatos(request.idInscripcion());

            Calificacion datosMapeados = calificacionMapper.requestToEntity(request);

            calificacion.setInscripcion(datosMapeados.getInscripcion());
        }

        calificacion.setCalificacion(request.calificacion());
        calificacionRepository.save(calificacion);
        log.info("Calificación con id {} actualizada", id);
        return calificacionMapper.entityToResponse(calificacion);
    }

    @Override
    public void eliminar(Long id) {
        Calificacion calificacion = obtenerCalificacionOException(id);

        log.info("Eliminando calificación con id: {}", id);
        calificacionRepository.delete(calificacion);
        log.info("Calificación con id {} eliminado", id);
    }

    private Calificacion obtenerCalificacionOException(Long id) {
        log.info("Buscando calificación con id: {}", id);
        return calificacionRepository.findById(id).orElseThrow(() ->
                new RecursoNoEncontradoException("Calificación no encontrado con el id: " + id));
    }

    private void validarDatos(Long id) {
        if(calificacionRepository.existsByInscripcionId(id))
            throw new IllegalArgumentException("El alumno ya tienen una calificación registrada para esta inscripción");
    }
}
