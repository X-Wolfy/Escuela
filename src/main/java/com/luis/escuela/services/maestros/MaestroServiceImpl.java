package com.luis.escuela.services.maestros;

import com.luis.escuela.dto.maestros.MaestroRequest;
import com.luis.escuela.dto.maestros.MaestroResponse;
import com.luis.escuela.entities.Maestro;
import com.luis.escuela.exceptions.EntidadRelacionadaException;
import com.luis.escuela.exceptions.RecursoNoEncontradoException;
import com.luis.escuela.mappers.MaestroMapper;
import com.luis.escuela.repositories.GrupoRepository;
import com.luis.escuela.repositories.MaestroRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@AllArgsConstructor
@Transactional
@Slf4j
public class MaestroServiceImpl implements MaestroService {
    private final MaestroRepository maestroRepository;
    private final GrupoRepository grupoRepository;
    private final MaestroMapper maestroMapper;

    @Override
    @Transactional (readOnly = true)
    public List<MaestroResponse> listar() {
        log.info("Listado de todos los maestros solicitados");
        return maestroRepository.findAll().stream()
                .map(maestroMapper::entityToResponse).toList();
    }

    @Override
    @Transactional (readOnly = true)
    public MaestroResponse obtenerPorId(Long id) {
        return maestroMapper.entityToResponse(obtenerMaestroOException(id));
    }

    @Override
    public MaestroResponse registrar(MaestroRequest request) {
        log.info("registrando nuevo Maestro: {}", request.nombre());

        validarNombreUnico(request.nombre(), request.apellidoPaterno(), request.apellidoMaterno());
        validarEmailUnico(request.email());
        validarTelefonoUnico(request.telefono());

        Maestro maestro = maestroRepository.save(maestroMapper.requestToEntity(request));
        log.info("Nuevo Maestro registrado: {}", maestro.getNombre());

        return maestroMapper.entityToResponse(maestro);
    }

    @Override
    public MaestroResponse actualizar(MaestroRequest request, Long id) {
        Maestro maestro = obtenerMaestroOException(id);
        log.info("Actualizando maestro con id: {}", id);

        validarNombreUnicoActualizado(request.nombre(), request.apellidoPaterno(), request.apellidoMaterno(), id);
        validarCambioUnicos(request, id);

        maestro.setNombre(request.nombre());
        maestro.setApellidoPaterno(request.apellidoPaterno());
        maestro.setApellidoMaterno(request.apellidoMaterno());
        maestro.setEmail(request.email());
        maestro.setTelefono(request.telefono());

        log.info("Maestro con id {} actualizado", id);
        return maestroMapper.entityToResponse(maestro);
    }

    @Override
    public void eliminar(Long id) {
        Maestro maestro = obtenerMaestroOException(id);

        log.info("Eliminando Maestro con id: {}", id);
        if(grupoRepository.existsByMaestroId(id)) {
            throw new EntidadRelacionadaException("No se puede eliminar al Maestro ya que tiene grupos asignados");
        }

        maestroRepository.delete(maestro);
        log.info("Maestro con id {} eliminado", id);
    }

    private Maestro obtenerMaestroOException(Long id) {
        log.info("Buscando maestro con id: {}", id);
        return maestroRepository.findById(id).orElseThrow(() ->
                new RecursoNoEncontradoException("Maestro no encontrado con el id: " + id));
    }

    private void validarNombreUnico(String nombre, String apellidoPaterno, String apellidoMaterno) {
        if(maestroRepository.existsByNombreIgnoreCaseAndApellidoPaternoIgnoreCaseAndApellidoMaternoIgnoreCase(nombre, apellidoPaterno, apellidoMaterno))
            throw new IllegalArgumentException("Ya existe un maestro registrado con nombre: " + nombre + " " + apellidoPaterno + " " + apellidoMaterno);
    }

    private void validarNombreUnicoActualizado(String nombre, String apellidoPaterno, String apellidoMaterno, Long id) {
        if(maestroRepository.existsByNombreIgnoreCaseAndApellidoPaternoIgnoreCaseAndApellidoMaternoIgnoreCaseAndIdNot(nombre, apellidoPaterno, apellidoMaterno, id))
            throw new IllegalArgumentException("Ya existe un maestro registrado con nombre: " + nombre + " " + apellidoPaterno + " " + apellidoMaterno);
    }

    private void validarEmailUnico(String email) {
        if(maestroRepository.existsByEmailIgnoreCase(email))
            throw new IllegalArgumentException("Ya existe un maestro registrado con el email: " + email);
    }

    private void validarTelefonoUnico(String telefono) {
        if(maestroRepository.existsByTelefono(telefono))
            throw new IllegalArgumentException("Ya existe un maestro registrado con el teléfono: " + telefono);

    }

    private void validarCambioUnicos(MaestroRequest request, Long id) {
        if(maestroRepository.existsByEmailIgnoreCaseAndIdNot(request.email(), id))
            throw new IllegalArgumentException("Ya existe un maestro registrado con el email: " + request.email());

        if(maestroRepository.existsByTelefonoAndIdNot(request.telefono(), id))
            throw new IllegalArgumentException("Ya existe un maestro registrado con el teléfono: " + request.telefono());

    }
}
