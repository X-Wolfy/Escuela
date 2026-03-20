package com.luis.escuela.dto.inscripciones;

import com.luis.escuela.dto.datos.DatosAlumno;
import com.luis.escuela.dto.datos.DatosGrupo;

import java.math.BigDecimal;

public record InscripcionResponse(
        Long id,
        DatosAlumno alumno,
        DatosGrupo grupo,
        BigDecimal calificacion,
        String fechaInscripcion
) {
}
