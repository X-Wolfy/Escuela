package com.luis.escuela.mappers;

import com.luis.escuela.dto.datos.DatosGrupo;
import com.luis.escuela.dto.horarios.HorarioRequest;
import com.luis.escuela.dto.horarios.HorarioResponse;
import com.luis.escuela.entities.Grupo;
import com.luis.escuela.entities.Horario;
import com.luis.escuela.enums.DiasSemana;
import com.luis.escuela.repositories.GrupoRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class HorarioMapper implements CommonMapper<HorarioRequest, HorarioResponse, Horario> {
    private GrupoRepository grupoRepository;

    @Override
    public Horario requestToEntity(HorarioRequest request) {
        if(request == null) return null;

        Grupo grupo = grupoRepository.findById(request.idGrupo()).orElseThrow(() ->
                new IllegalArgumentException("Grupo no encontrado con id: " + request.idGrupo()));

        return Horario.builder()
                .grupo(grupo)
                .dia(DiasSemana.fromDescripcion(request.dia()))
                .horaInicio(request.horaInicio())
                .horaFin(request.horaFin())
                .build();
    }

    @Override
    public HorarioResponse entityToResponse(Horario entity) {
        if(entity == null) return null;

        DatosGrupo datosGrupo = new DatosGrupo(
            entity.getGrupo().getCurso().getNombre(),
            String.join(" ",
                    entity.getGrupo().getMaestro().getNombre(),
                    entity.getGrupo().getMaestro().getApellidoPaterno(),
                    entity.getGrupo().getMaestro().getApellidoMaterno()),
            entity.getGrupo().getAula().getNombre(),
            entity.getGrupo().getPeriodo()
        );

        String horario = formatearHorario(entity);

        return new HorarioResponse(
                entity.getId(),
                datosGrupo,
                horario
        );
    }

    private String formatearHorario(Horario horario) {
        String diaFormateado = horario.getDia().getDescripcion();
        return diaFormateado + " " + horario.getHoraInicio() + " " + horario.getHoraFin();
    }
}
