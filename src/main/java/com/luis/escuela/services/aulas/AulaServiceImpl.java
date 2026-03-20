package com.luis.escuela.services.aulas;

import com.luis.escuela.dto.aulas.AulaRequest;
import com.luis.escuela.dto.aulas.AulaResponse;
import com.luis.escuela.entities.Aula;
import com.luis.escuela.exceptions.EntidadRelacionadaException;
import com.luis.escuela.exceptions.RecursoNoEncontradoException;
import com.luis.escuela.mappers.AulaMapper;
import com.luis.escuela.repositories.AulaRepository;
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
public class AulaServiceImpl implements AulaService {
    private final AulaRepository aulaRepository;
    private final GrupoRepository grupoRepository;
    private final AulaMapper aulaMapper;

    @Override
    @Transactional(readOnly = true)
    public List<AulaResponse> listar() {
        log.info("Listado de todas las aulas solicitadas");
        return aulaRepository.findAll().stream()
                .map(aulaMapper::entityToResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public AulaResponse obtenerPorId(Long id) {
        return aulaMapper.entityToResponse(obtenerAulaOException(id));
    }

    @Override
    public AulaResponse registrar(AulaRequest request) {
        log.info("registrando nueva Aula: {}", request.nombre());

        validarAulaUnica(request.nombre());

        Aula aula = aulaRepository.save(aulaMapper.requestToEntity(request));
        log.info("Nueva Aula registrada: {}", aula.getNombre());
        return aulaMapper.entityToResponse(aula);
    }

    @Override
    public AulaResponse actualizar(AulaRequest request, Long id) {
        Aula aula = obtenerAulaOException(id);
        log.info("Actualizando aula con id: {}", id);

        validarAulaUnicaActualizado(request.nombre(), id);

        aula.setNombre(request.nombre());
        aula.setCapacidad(request.capacidad());

        log.info("Aula con id {} actualizada", id);
        return aulaMapper.entityToResponse(aula);
    }

    @Override
    public void eliminar(Long id) {
        Aula aula =  obtenerAulaOException(id);
        log.info("Eliminando Aula con id: {}", id);
        if(grupoRepository.existsByAulaId(id))
            throw new EntidadRelacionadaException("No se puede eliminar al Aula ya que tiene grupos asignados");

        aulaRepository.delete(aula);
        log.info("Aula con id {} eliminada", id);
    }

    private Aula obtenerAulaOException(Long id) {
        log.info("Buscando aula con id: {}", id);
        return aulaRepository.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Aula no encontrada con el id: " + id));
    }

    private void validarAulaUnica(String nombre) {
        if(aulaRepository.existsByNombreIgnoreCase(nombre))
            throw new IllegalArgumentException("Ya existe un aula registrada con el nombre: " + nombre);
    }

    private void validarAulaUnicaActualizado(String nombre, Long id) {
        if(aulaRepository.existsByNombreIgnoreCaseAndIdNot(nombre, id))
            throw new  IllegalArgumentException("Ya existe un aula registrada con el nombre: " + nombre);
    }
}
