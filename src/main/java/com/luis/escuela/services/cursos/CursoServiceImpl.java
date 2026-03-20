package com.luis.escuela.services.cursos;

import com.luis.escuela.dto.cursos.CursoRequest;
import com.luis.escuela.dto.cursos.CursoResponse;
import com.luis.escuela.entities.Curso;
import com.luis.escuela.exceptions.RecursoNoEncontradoException;
import com.luis.escuela.mappers.CursoMapper;
import com.luis.escuela.repositories.CursoRepository;
import com.luis.escuela.repositories.GrupoRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@AllArgsConstructor
@Transactional
@Slf4j
public class CursoServiceImpl implements CursoService {
    private final CursoRepository cursoRepository;
    private final GrupoRepository grupoRepository;
    private final CursoMapper cursoMapper;

    @Override
    @Transactional(readOnly = true)
    public List<CursoResponse> listar() {
        log.info("Listado de todos los cursos solicitados");
        return cursoRepository.findAll().stream()
                .map(cursoMapper::entityToResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CursoResponse obtenerPorId(Long id) {
        return cursoMapper.entityToResponse(obtenerCursoOException(id));
    }

    @Override
    public CursoResponse registrar(CursoRequest request) {
        log.info("registrando nuevo Curso: {}", request.nombre());

        validarCursoUnico(request.nombre());

        Curso curso = cursoRepository.save(cursoMapper.requestToEntity(request));
        log.info("Nuevo Curso registrado: {}", curso.getNombre());
        return cursoMapper.entityToResponse(curso);
    }

    @Override
    public CursoResponse actualizar(CursoRequest request, Long id) {
        Curso curso = obtenerCursoOException(id);
        log.info("Actualizando curso con id: {}", id);

        validarCursoUnicoActualizado(request.nombre(), id);

        curso.setNombre(request.nombre());
        curso.setDescripcion(request.descripcion());
        curso.setCreditos(request.creditos());

        log.info("Curso con id {} actualizado", id);
        return cursoMapper.entityToResponse(curso);
    }

    @Override
    public void eliminar(Long id) {
        Curso curso = obtenerCursoOException(id);

        log.info("Eliminando Curso con id: {}", id);
        if(grupoRepository.existsByCursoId(id))
            throw new IllegalArgumentException("No se puede eliminar el curso ya que tiene grupos asignados");

        cursoRepository.delete(curso);
        log.info("Curso con id {} eliminado", id);
    }

    private Curso obtenerCursoOException(Long id) {
        log.info("Buscando curso con id: {}", id);
        return cursoRepository.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Curso no encontrado con el id: " + id));
    }

    private void validarCursoUnico(String nombre) {
        if(cursoRepository.existsByNombreIgnoreCase(nombre)) {
            throw new IllegalArgumentException("Ya existe un curso registrado con el nombre: " + nombre);
        }
    }

    private void validarCursoUnicoActualizado(String nombre, Long id) {
        if(cursoRepository.existsByNombreIgnoreCaseAndIdNot(nombre, id)) {
            throw new IllegalArgumentException("Ya existe un curso registrado con el nombre: " + nombre);
        }
    }
}
