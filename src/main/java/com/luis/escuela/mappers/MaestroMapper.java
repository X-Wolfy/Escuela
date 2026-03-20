package com.luis.escuela.mappers;

import com.luis.escuela.dto.datos.DatosCurso;
import com.luis.escuela.dto.maestros.MaestroRequest;
import com.luis.escuela.dto.maestros.MaestroResponse;
import com.luis.escuela.entities.Maestro;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@AllArgsConstructor
public class MaestroMapper implements CommonMapper<MaestroRequest, MaestroResponse, Maestro> {

    private final CursoMapper cursoMapper;

    @Override
    public Maestro requestToEntity(MaestroRequest request) {
        if(request == null) return null;
        return Maestro.builder()
                .nombre(request.nombre())
                .apellidoPaterno(request.apellidoPaterno())
                .apellidoMaterno(request.apellidoMaterno())
                .email(request.email())
                .telefono(request.telefono())
                .grupos(new ArrayList<>())
                .build();
    }

    @Override
    public MaestroResponse entityToResponse(Maestro entity) {
        if(entity == null) return null;

        List<DatosCurso> cursos = maestroToDatosCurso(entity);

        return new MaestroResponse(
                entity.getId(),
                String.join(" ",
                        entity.getNombre(),
                        entity.getApellidoPaterno(),
                        entity.getApellidoMaterno()),
                entity.getEmail(),
                entity.getTelefono(),
                cursos);
    }

    private List<DatosCurso> maestroToDatosCurso(Maestro maestro){
        if(maestro == null) return null;
        return maestro.getGrupos().stream()
                .map(grupo -> cursoMapper.cursoToDatosCurso(grupo.getCurso())).toList();
    }
}
