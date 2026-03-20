package com.luis.escuela.services.alumnos;

import com.luis.escuela.dto.alumnos.AlumnoRequest;
import com.luis.escuela.dto.alumnos.AlumnoResponse;
import com.luis.escuela.entities.Alumno;
import com.luis.escuela.exceptions.EntidadRelacionadaException;
import com.luis.escuela.exceptions.RecursoNoEncontradoException;
import com.luis.escuela.mappers.AlumnoMapper;
import com.luis.escuela.repositories.AlumnoRepository;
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
public class AlumnoServiceImpl implements AlumnoService {
    private final AlumnoRepository alumnoRepository;
    private final InscripcionRepository inscripcionRepository;
    private final AlumnoMapper alumnoMapper;

    @Override
    @Transactional(readOnly = true)
    public List<AlumnoResponse> listar() {
        log.info("Listado de todos los alumnos solicitados");
        return alumnoRepository.findAll().stream()
                .map(alumnoMapper::entityToResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public AlumnoResponse obtenerPorId(Long id) {
        return alumnoMapper.entityToResponse(obtenerAlumnoOException(id));
    }

    @Override
    public AlumnoResponse registrar(AlumnoRequest request) {
        log.info("Registrando nuevo Alumno: {}", request.nombre());
        validarNombreUnico(
                request.nombre(),
                request.apellidoPaterno(),
                request.apellidoMaterno()
        );

        String matricula = generarMatricula(
                request.nombre(),
                request.apellidoPaterno(),
                request.apellidoMaterno());

        String email = generarEmail(
                request.nombre(),
                request.apellidoPaterno(),
                request.apellidoMaterno());

        Alumno alumno = alumnoRepository.save(alumnoMapper.requestToEntity(request,matricula,email));
        log.info("Nuevo Alumno registrado con matricula: {}", matricula);
        return alumnoMapper.entityToResponse(alumno);
    }

    @Override
    public AlumnoResponse actualizar(AlumnoRequest request, Long id) {
        Alumno alumno = obtenerAlumnoOException(id);
        log.info("Actualizando Alumno con id: {}", id);

        validarNombreUnicoActualizado(
                request.nombre(),
                request.apellidoPaterno(),
                request.apellidoMaterno(),
                id);

        if(cambioDatosAlumno(request,alumno)){
            alumno.setNombre(request.nombre());
            alumno.setApellidoPaterno(request.apellidoPaterno());
            alumno.setApellidoMaterno(request.apellidoMaterno());

            regenerarDatosAcademicosAlumno(alumno, request);
            log.info("Datos académicos regenerados para el Alumno con id: {}", id);
        }
        return alumnoMapper.entityToResponse(alumno);
    }

    @Override
    public void eliminar(Long id) {
        Alumno alumno = obtenerAlumnoOException(id);
        log.info("Eliminando Alumno con id: {}", id);
        if(inscripcionRepository.existsByAlumnoId(id))
            throw new EntidadRelacionadaException("No se puede eliminar el Alumno ya que tiene inscripciones asignadas");

        alumnoRepository.delete(alumno);
        log.info("Alumno con id {} eliminado", id);
    }

    private Alumno obtenerAlumnoOException(Long id) {
        log.info("Buscando Alumno con id: {}", id);
        return alumnoRepository.findById(id).orElseThrow(() ->
                new RecursoNoEncontradoException("Alumno no encontrado con el id: " + id));
    }

    private void validarNombreUnico(String nombre, String apellidoPaterno, String apellidoMaterno) {
        if(alumnoRepository.existsByNombreIgnoreCaseAndApellidoPaternoIgnoreCaseAndApellidoMaternoIgnoreCase(nombre, apellidoPaterno, apellidoMaterno))
            throw new IllegalArgumentException("Ya existe un alumno registrado con el nombre: " + nombre + " " + apellidoPaterno + " " + apellidoMaterno);
    }

    private void validarNombreUnicoActualizado(String nombre, String apellidoPaterno, String apellidoMaterno, Long id) {
        if(alumnoRepository.existsByNombreIgnoreCaseAndApellidoPaternoIgnoreCaseAndApellidoMaternoIgnoreCaseAndIdNot(nombre, apellidoPaterno, apellidoMaterno, id))
            throw new IllegalArgumentException("Ya existe un alumno registrada con el nombre: " + nombre + " " + apellidoPaterno + " " + apellidoMaterno);
    }

    private String generarMatricula(String nombre, String apellidoPaterno,  String apellidoMaterno) {
        log.info("Generando matricula...");
        return alumnoRepository.generarMatricula(nombre, apellidoPaterno, apellidoMaterno);
    }

    private String generarEmail(String nombre, String apellidoPaterno,  String apellidoMaterno) {
        log.info("Generando email...");
        return alumnoRepository.generarEmail(nombre, apellidoPaterno, apellidoMaterno);
    }

    private boolean cambioDatosAlumno(AlumnoRequest request, Alumno alumno) {
        log.info("Validando si hay cambios en los datos del Alumno...");
        return !request.nombre().equalsIgnoreCase(alumno.getNombre()) ||
                !request.apellidoPaterno().equalsIgnoreCase(alumno.getApellidoPaterno()) ||
                !request.apellidoMaterno().equalsIgnoreCase(alumno.getApellidoMaterno());

    }

    private void regenerarDatosAcademicosAlumno(Alumno alumno, AlumnoRequest request) {
        String matricula = generarMatricula(
                request.nombre(),
                request.apellidoPaterno(),
                request.apellidoMaterno());

        String email = generarEmail(
                request.nombre(),
                request.apellidoPaterno(),
                request.apellidoMaterno());

        alumno.setMatricula(matricula);
        alumno.setEmail(email);
    }
}
