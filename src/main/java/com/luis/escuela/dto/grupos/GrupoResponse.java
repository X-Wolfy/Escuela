package com.luis.escuela.dto.grupos;

import com.luis.escuela.dto.datos.DatosAula;
import com.luis.escuela.dto.datos.DatosCurso;
import com.luis.escuela.dto.datos.DatosMaestro;

import java.util.List;

public record GrupoResponse(
        Long id,
        DatosCurso cursos,
        DatosMaestro maestros,
        DatosAula aulas,
        List<String> horarios,
        String periodo
) {
}
