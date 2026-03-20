package com.luis.escuela.dto.horarios;

import com.luis.escuela.dto.datos.DatosGrupo;

public record HorarioResponse(
        Long id,
        DatosGrupo grupo,
        String horario
) {

}
