package com.luis.escuela.mappers;

import com.luis.escuela.dto.calificaciones.CalificacionRequest;
import com.luis.escuela.dto.calificaciones.CalificacionResponse;
import com.luis.escuela.dto.datos.DatosAlumno;
import com.luis.escuela.dto.datos.DatosGrupo;
import com.luis.escuela.dto.datos.DatosInscripcion;
import com.luis.escuela.entities.Calificacion;
import com.luis.escuela.entities.Inscripcion;
import com.luis.escuela.repositories.InscripcionRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Component
@AllArgsConstructor
public class CalificacionMapper implements CommonMapper<CalificacionRequest, CalificacionResponse, Calificacion> {
    private InscripcionRepository inscripcionRepository;
    @Override
    public Calificacion requestToEntity(CalificacionRequest request) {
        if(request == null) return null;

        Inscripcion inscripcion = inscripcionRepository.findById(request.idInscripcion()).orElseThrow(() ->
                new IllegalArgumentException("Inscripción no encontrado con id: " + request.idInscripcion()));

        return Calificacion.builder()
                .inscripcion(inscripcion)
                .calificacion(request.calificacion())
                .fechaRegistro(LocalDate.now())
                .build();
    }

    @Override
    public CalificacionResponse entityToResponse(Calificacion entity) {
        if(entity == null) return null;

        DateTimeFormatter formatoFecha = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        String fechaIngresoStr = (entity.getInscripcion().getAlumno().getFechaIngreso() != null) ?
                entity.getInscripcion().getAlumno().getFechaIngreso().format(formatoFecha) : null;

        String fechaInscripcionStr = (entity.getInscripcion().getFecha() != null) ?
                entity.getInscripcion().getFecha().format(formatoFecha) : null;

        String fechaRegistroStr =  (entity.getFechaRegistro() != null) ?
                entity.getFechaRegistro().format(formatoFecha) : null;

        DatosAlumno datosAlumno = new DatosAlumno(
                String.join(" ",
                        entity.getInscripcion().getAlumno().getNombre(),
                        entity.getInscripcion().getAlumno().getApellidoPaterno(),
                        entity.getInscripcion().getAlumno().getApellidoMaterno()),
                entity.getInscripcion().getAlumno().getMatricula(),
                entity.getInscripcion().getAlumno().getEmail(),
                fechaIngresoStr
        );

        DatosGrupo datosGrupo = new DatosGrupo(
                entity.getInscripcion().getGrupo().getCurso().getNombre(),
                String.join(" ",
                        entity.getInscripcion().getGrupo().getMaestro().getNombre(),
                        entity.getInscripcion().getGrupo().getMaestro().getApellidoPaterno(),
                        entity.getInscripcion().getGrupo().getMaestro().getApellidoMaterno()),
                entity.getInscripcion().getGrupo().getAula().getNombre(),
                entity.getInscripcion().getGrupo().getPeriodo()
        );

        DatosInscripcion datosInscripcion = new DatosInscripcion(
                datosAlumno,
                datosGrupo,
                fechaInscripcionStr
        );

        return new CalificacionResponse(
                entity.getId(),
                datosInscripcion,
                entity.getCalificacion(),
                fechaRegistroStr
        );
    }
}
