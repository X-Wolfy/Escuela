package com.luis.escuela.services.grupos;

import com.luis.escuela.dto.grupos.GrupoRequest;
import com.luis.escuela.dto.grupos.GrupoResponse;
import com.luis.escuela.entities.Grupo;
import com.luis.escuela.exceptions.EntidadRelacionadaException;
import com.luis.escuela.exceptions.RecursoNoEncontradoException;
import com.luis.escuela.mappers.GrupoMapper;
import com.luis.escuela.repositories.*;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@AllArgsConstructor
@Transactional
@Slf4j
public class GrupoServiceImpl implements GrupoService {
    private GrupoRepository grupoRepository;
    private InscripcionRepository inscripcionRepository;
    private HorarioRepository horarioRepository;
    private GrupoMapper grupoMapper;

    @Override
    @Transactional(readOnly = true)
    public List<GrupoResponse> listar() {
        log.info("Listado de todos los grupos solicitados");
        return grupoRepository.findAll().stream()
                .map(grupoMapper::entityToResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public GrupoResponse obtenerPorId(Long id) {
        return grupoMapper.entityToResponse(obtenerGrupoOException(id));
    }

    @Override
    public GrupoResponse registrar(GrupoRequest request) {
        log.info("registrando nuevo Grupo");

        validarCombinacion(request.idCurso(), request.idMaestro(), request.idAula(), request.periodo());

        Grupo grupo = grupoRepository.save(grupoMapper.requestToEntity(request));
        log.info("Nuevo Grupo registrado: {}", grupo.getId());
        return grupoMapper.entityToResponse(grupo);
    }

    @Override
    public GrupoResponse actualizar(GrupoRequest request, Long id) {
        Grupo grupo = obtenerGrupoOException(id);
        log.info("Actualizando Grupo con id: {}", id);

        validarCombinacionActualizada(request.idCurso(), request.idMaestro(), request.idAula(), request.periodo(), id);

        Grupo grupoAux = grupoMapper.requestToEntity(request);
        grupo.setCurso(grupoAux.getCurso());
        grupo.setMaestro(grupoAux.getMaestro());
        grupo.setAula(grupoAux.getAula());
        grupo.setPeriodo(grupoAux.getPeriodo());
        grupoRepository.save(grupo);
        return grupoMapper.entityToResponse(grupo);
    }

    @Override
    public void eliminar(Long id) {
        Grupo grupo = obtenerGrupoOException(id);

        log.info("Eliminando grupo con id: {}", id);
        if(inscripcionRepository.existsByGrupoId(id))
            throw new EntidadRelacionadaException("No se puede eliminar al grupo ya que tiene inscripciones asignadas");

        if(horarioRepository.existsByGrupoId(id))
            throw new EntidadRelacionadaException("No se puede eliminar al grupo ya que tiene horarios asignados");

        grupoRepository.delete(grupo);
        log.info("Grupo con id {} eliminado", id);
    }

    private Grupo obtenerGrupoOException(Long id) {
        log.info("Buscando grupo con id: {}", id);
        return grupoRepository.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Grupo no encontrado con el id: " + id));
    }

    private void validarCombinacion(Long idCurso, Long idMaestro, Long idAula, String periodo) {
        if(grupoRepository.existsByCursoIdAndMaestroIdAndAulaIdAndPeriodo(idCurso, idMaestro, idAula, periodo))
            throw new IllegalArgumentException("ya existe un grupo registrado con el id de curso: " + idCurso +
                    ", id de maestro: " + idMaestro + ", id de aula: " + idAula + ", periodo: " + periodo);
    }

    private void validarCombinacionActualizada(Long idCurso, Long idMaestro, Long idAula, String periodo, Long id) {
        if(grupoRepository.existsByCursoIdAndMaestroIdAndAulaIdAndPeriodoAndIdNot(idCurso, idMaestro, idAula, periodo, id))
            throw new IllegalArgumentException("ya existe un grupo registrado con el id de curso: " + idCurso +
                    ", id de maestro: " + idMaestro + ", id de aula: " + idAula + ", periodo: " + periodo);
    }
}
