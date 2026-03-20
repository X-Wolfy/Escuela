package com.luis.escuela.services.inscripciones;

import com.luis.escuela.dto.inscripciones.InscripcionRequest;
import com.luis.escuela.dto.inscripciones.InscripcionResponse;
import com.luis.escuela.entities.Inscripcion;
import com.luis.escuela.exceptions.EntidadRelacionadaException;
import com.luis.escuela.exceptions.RecursoNoEncontradoException;
import com.luis.escuela.mappers.InscripcionMapper;
import com.luis.escuela.repositories.CalificacionRepository;
import com.luis.escuela.repositories.InscripcionRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@AllArgsConstructor
@Transactional
@Slf4j
public class InscripcionServiceImpl implements InscripcionService {
    private InscripcionRepository inscripcionRepository;
    private CalificacionRepository calificacionRepository;
    private InscripcionMapper inscripcionMapper;


    @Override
    @Transactional(readOnly = true)
    public List<InscripcionResponse> listar() {
        log.info("Listado de todas las inscripciones solicitadas");
        return inscripcionRepository.findAll().stream()
                .map(inscripcionMapper::entityToResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public InscripcionResponse obtenerPorId(Long id) {
        return inscripcionMapper.entityToResponse(obtenerInscripcionOException(id));
    }

    @Override
    public InscripcionResponse registrar(InscripcionRequest request) {
        log.info("registrando nueva Inscripción");

        validarCombinacion(request.idAlumno(), request.idGrupo());

        Inscripcion inscripcion = inscripcionRepository.save(inscripcionMapper.requestToEntity(request));
        log.info("Nueva Inscripción registrado: {}", inscripcion.getId());
        return inscripcionMapper.entityToResponse(inscripcion);
    }

    @Override
    public InscripcionResponse actualizar(InscripcionRequest request, Long id) {
        Inscripcion inscripcion = obtenerInscripcionOException(id);
        log.info("Actualizando Inscripción con id: {}", id);

        validarCombinacionActualizada(request.idAlumno(), request.idGrupo(), id);

        Inscripcion inscripcionAux = inscripcionMapper.requestToEntity(request);
        inscripcion.setAlumno(inscripcionAux.getAlumno());
        inscripcion.setGrupo(inscripcionAux.getGrupo());

        log.info("Inscripción con id {} actualizada", id);
        return inscripcionMapper.entityToResponse(inscripcion);
    }

    @Override
    public void eliminar(Long id) {
        Inscripcion inscripcion = obtenerInscripcionOException(id);

        log.info("Eliminando inscripción con id: {}", id);
        if(calificacionRepository.existsByInscripcionId(id))
            throw new EntidadRelacionadaException("No se puede eliminar la inscripción ya que tiene calificaciones asignadas");

        inscripcionRepository.delete(inscripcion);
        log.info("Inscripción con id {} eliminado", id);
    }

    private Inscripcion obtenerInscripcionOException(Long id) {
        log.info("Buscando inscripción con id: {}", id);
        return inscripcionRepository.findById(id).orElseThrow(() ->
                new RecursoNoEncontradoException("Inscripción no encontrado con el id: " + id));
    }

    private void validarCombinacion(Long idAlumno, Long idGrupo) {
        if(inscripcionRepository.existsByAlumnoIdAndGrupoId(idAlumno, idGrupo)) {
            throw new IllegalArgumentException("Ya existe inscrito un alumno con el id: " + idAlumno + " en un grupo con id: " + idGrupo);
        }
    }

    private void validarCombinacionActualizada(Long idAlumno, Long idGrupo, Long id){
        if(inscripcionRepository.existsByAlumnoIdAndGrupoIdAndIdNot(idAlumno, idGrupo, id)) {
            throw new IllegalArgumentException("Ya existe inscrito un alumno con el id: " + idAlumno + " en un grupo con id: " + idGrupo);
        }
    }
}
