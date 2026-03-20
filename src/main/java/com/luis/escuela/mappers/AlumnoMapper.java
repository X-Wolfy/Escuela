package com.luis.escuela.mappers;

import com.luis.escuela.dto.alumnos.AlumnoRequest;
import com.luis.escuela.dto.alumnos.AlumnoResponse;
import com.luis.escuela.dto.datos.DatosCalificacion;
import com.luis.escuela.entities.Alumno;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;

@Component
public class AlumnoMapper implements CommonMapper<AlumnoRequest, AlumnoResponse, Alumno>{
    private final DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @Override
    public Alumno requestToEntity(AlumnoRequest request) {
        if(request == null) return null;
        return Alumno.builder()
                .nombre(request.nombre())
                .apellidoPaterno(request.apellidoPaterno())
                .apellidoMaterno(request.apellidoMaterno())
                .fechaIngreso(LocalDate.now())
                .build();
    }

    public Alumno requestToEntity(AlumnoRequest request, String matricula, String email) {
        if(request == null) return null;
        Alumno alumno = requestToEntity(request);
        alumno.setMatricula(matricula);
        alumno.setEmail(email);
        return alumno;
    }

    @Override
    public AlumnoResponse entityToResponse(Alumno entity) {
       if(entity == null) return null;

       List<DatosCalificacion> calificaciones = alumnoToDatosCalificacion(entity);

       return new AlumnoResponse(
               entity.getId(),
               String.join(" ",
                       entity.getNombre(),
                       entity.getApellidoPaterno(),
                       entity.getApellidoMaterno()),
               entity.getEmail(),
               entity.getMatricula(),
               entity.getFechaIngreso().format(formato),
               calificaciones,
               calificacionesToPromedio(calificaciones));
    }

    private List<DatosCalificacion> alumnoToDatosCalificacion(Alumno alumno) {
        if(alumno == null || alumno.getInscripciones() == null)
            return List.of();

        return alumno.getInscripciones().stream()
                .map(inscripcion -> new DatosCalificacion(
                        inscripcion.getGrupo().getCurso().getNombre(),
                        inscripcion.getGrupo().getPeriodo(),
                        inscripcion.getCalificacion() != null
                                ? inscripcion.getCalificacion().getCalificacion()
                                : null
                )).toList();
    }

    private BigDecimal calificacionesToPromedio(List<DatosCalificacion> calificaciones) {
        if (calificaciones == null || calificaciones.isEmpty())
            return BigDecimal.ZERO;

        // Filtrar las calificaciones no nulas
        List<BigDecimal> calificacionesValidas = calificaciones.stream()
                .map(DatosCalificacion::calificacion)
                .filter(Objects::nonNull).toList();

        if (calificacionesValidas.isEmpty()) {
            return BigDecimal.ZERO;
        }

        BigDecimal suma = calificacionesValidas.stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return suma.divide(BigDecimal.valueOf(calificacionesValidas.size()), 2, RoundingMode.HALF_UP);
    }
}
