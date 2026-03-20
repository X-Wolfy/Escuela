package com.luis.escuela.mappers;

import com.luis.escuela.dto.aulas.AulaRequest;
import com.luis.escuela.dto.aulas.AulaResponse;
import com.luis.escuela.entities.Aula;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class AulaMapper implements CommonMapper<AulaRequest, AulaResponse, Aula>{
    @Override
    public Aula requestToEntity(AulaRequest request) {
        if (request == null) return null;
        return Aula.builder()
                .nombre(request.nombre())
                .capacidad(request.capacidad())
                .build();
    }

    @Override
    public AulaResponse entityToResponse(Aula entity) {
        if (entity == null) return null;
        return new AulaResponse(
                entity.getId(),
                entity.getNombre(),
                entity.getCapacidad()
        );
    }
}
