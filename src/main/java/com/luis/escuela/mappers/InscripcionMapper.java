package com.luis.escuela.mappers;

import com.luis.escuela.dto.datos.DatosAlumno;
import com.luis.escuela.dto.datos.DatosGrupo;
import com.luis.escuela.dto.inscripciones.InscripcionRequest;
import com.luis.escuela.dto.inscripciones.InscripcionResponse;
import com.luis.escuela.entities.Alumno;
import com.luis.escuela.entities.Grupo;
import com.luis.escuela.entities.Inscripcion;
import com.luis.escuela.repositories.AlumnoRepository;
import com.luis.escuela.repositories.GrupoRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

import javax.swing.text.DateFormatter;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Component
@AllArgsConstructor
public class InscripcionMapper implements CommonMapper<InscripcionRequest, InscripcionResponse, Inscripcion> {
    private final AlumnoRepository alumnoRepository;
    private final GrupoRepository grupoRepository;

    @Override
    public Inscripcion requestToEntity(InscripcionRequest request) {
        if(request == null) return null;

        Alumno alumno = alumnoRepository.findById(request.idAlumno()).orElseThrow(() ->
                new IllegalArgumentException("Alumno no encontrado con id: " + request.idAlumno()));

        Grupo grupo = grupoRepository.findById(request.idGrupo()).orElseThrow(() ->
                new IllegalArgumentException("Grupo no encontrado con id: " + request.idGrupo()));

        return Inscripcion.builder()
                .alumno(alumno)
                .grupo(grupo)
                .fecha(LocalDate.now())
                .build();
    }

    @Override
    public InscripcionResponse entityToResponse(Inscripcion entity) {
        if(entity == null) return null;

        DateTimeFormatter formatoFecha = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        String fechaIngresoStr = (entity.getAlumno().getFechaIngreso() != null) ?
                entity.getAlumno().getFechaIngreso().format(formatoFecha) : null;

        String fechaInscripcionStr = (entity.getFecha() != null) ?
                entity.getFecha().format(formatoFecha) : null;

        BigDecimal calificacionFinal = null;
        if(entity.getCalificacion() != null && entity.getCalificacion().getCalificacion() != null) {
            BigDecimal valor = entity.getCalificacion().getCalificacion();
            if(valor.compareTo(BigDecimal.ZERO) != 0) {
                calificacionFinal = valor;
            }
        }

        DatosAlumno datosAlumno = new DatosAlumno(
                String.join(" ",
                        entity.getAlumno().getNombre(),
                        entity.getAlumno().getApellidoPaterno(),
                        entity.getAlumno().getApellidoMaterno()),
                entity.getAlumno().getMatricula(),
                entity.getAlumno().getEmail(),
                fechaIngresoStr
        );

        DatosGrupo datosGrupo = new DatosGrupo(
            entity.getGrupo().getCurso().getNombre(),
            String.join(" ",
                    entity.getGrupo().getMaestro().getNombre(),
                    entity.getGrupo().getMaestro().getApellidoPaterno(),
                    entity.getGrupo().getMaestro().getApellidoMaterno()),
            entity.getGrupo().getAula().getNombre(),
            entity.getGrupo().getPeriodo()
        );

        return new InscripcionResponse(
                entity.getId(),
                datosAlumno,
                datosGrupo,
                calificacionFinal,
                fechaInscripcionStr
        );
    }
}
