package com.luis.escuela.mappers;

import com.luis.escuela.dto.datos.DatosAula;
import com.luis.escuela.dto.datos.DatosCurso;
import com.luis.escuela.dto.datos.DatosMaestro;
import com.luis.escuela.dto.grupos.GrupoRequest;
import com.luis.escuela.dto.grupos.GrupoResponse;
import com.luis.escuela.entities.*;
import com.luis.escuela.repositories.AulaRepository;
import com.luis.escuela.repositories.CursoRepository;
import com.luis.escuela.repositories.MaestroRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@AllArgsConstructor
public class GrupoMapper implements CommonMapper<GrupoRequest, GrupoResponse, Grupo> {
    private final CursoRepository cursoRepository;
    private final AulaRepository aulaRepository;
    private final MaestroRepository maestroRepository;

    @Override
    public Grupo requestToEntity(GrupoRequest request) {
        if(request == null) return null;

        Curso curso = cursoRepository.findById(request.idCurso()).orElseThrow(() ->
                new IllegalArgumentException("Curso no encontrado con id: " + request.idCurso()));

        Maestro maestro = maestroRepository.findById(request.idMaestro()).orElseThrow(() ->
                new IllegalArgumentException("Maestro no encontrado con id: " + request.idMaestro()));

        Aula aula = aulaRepository.findById(request.idAula()).orElseThrow(() ->
                new IllegalArgumentException("Aula no encontrado con id: " + request.idAula()));

        return Grupo.builder()
                .curso(curso)
                .maestro(maestro)
                .aula(aula)
                .periodo(request.periodo())
                .build();
    }

    @Override
    public GrupoResponse entityToResponse(Grupo entity) {
        if(entity == null) return null;

        DatosCurso datosCurso = new DatosCurso(
                entity.getCurso().getNombre(),
                entity.getCurso().getDescripcion(),
                entity.getCurso().getCreditos()
        );

        DatosMaestro datosMaestro = new DatosMaestro(
                String.join(" ",
                        entity.getMaestro().getNombre(),
                        entity.getMaestro().getApellidoPaterno(),
                        entity.getMaestro().getApellidoMaterno()),
                entity.getMaestro().getEmail(),
                entity.getMaestro().getTelefono()
        );

        DatosAula datosAula = new DatosAula(
                entity.getAula().getNombre(),
                entity.getAula().getCapacidad()
        );

        List<String> listaHorario = (entity.getHorario() != null)
                ? entity.getHorario().stream()
                    .map(this::formatearHorario)
                    .toList()
                : new ArrayList<>();

        return new GrupoResponse(
                entity.getId(),
                datosCurso,
                datosMaestro,
                datosAula,
                listaHorario,
                entity.getPeriodo()
        );
    }

    private String formatearHorario(Horario horario) {
        String diaFormateado = horario.getDia().getDescripcion();
        return diaFormateado + " " + horario.getHoraInicio() + " - " + horario.getHoraFin();
    }
}
