package com.luis.escuela.services.horarios;

import com.luis.escuela.dto.horarios.HorarioRequest;
import com.luis.escuela.dto.horarios.HorarioResponse;
import com.luis.escuela.entities.Horario;
import com.luis.escuela.enums.DiasSemana;
import com.luis.escuela.exceptions.RecursoNoEncontradoException;
import com.luis.escuela.mappers.HorarioMapper;
import com.luis.escuela.repositories.GrupoRepository;
import com.luis.escuela.repositories.HorarioRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.List;

@Service
@AllArgsConstructor
@Transactional
@Slf4j
public class HorarioServiceImpl implements HorarioService {
    private final HorarioRepository horarioRepository;
    private final GrupoRepository  grupoRepository;
    private final HorarioMapper horarioMapper;

    @Override
    @Transactional(readOnly = true)
    public List<HorarioResponse> listar() {
        log.info("Listado de todos los horarios solicitados");
        return horarioRepository.findAll().stream()
                .map(horarioMapper::entityToResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public HorarioResponse obtenerPorId(Long id) {
        return horarioMapper.entityToResponse(obtenerHorarioOException(id));
    }

    @Override
    public HorarioResponse registrar(HorarioRequest request) {
        log.info("registrando nuevo Horario");
        Horario horario = horarioMapper.requestToEntity(request);

        validarCoherenciaHoras(horario.getHoraInicio(), horario.getHoraFin());
        validarTraslapes(horario,null);

        horario = horarioRepository.save(horario);
        log.info("Nuevo horario registrado");
        return horarioMapper.entityToResponse(horario);
    }

    @Override
    public HorarioResponse actualizar(HorarioRequest request, Long id) {
        Horario horario = obtenerHorarioOException(id);
        log.info("Actualizando horario con id: {}", id);

        Horario horarioAux = horarioMapper.requestToEntity(request);
        validarCoherenciaHoras(horarioAux.getHoraInicio(), horarioAux.getHoraFin());
        validarTraslapes(horarioAux, id);

        horario.setGrupo(horarioAux.getGrupo());
        horario.setDia(horarioAux.getDia());
        horario.setHoraInicio(horarioAux.getHoraInicio());
        horario.setHoraFin(horarioAux.getHoraFin());
        horarioRepository.save(horario);

        log.info("Horario con id {} actualizado", id);
        return horarioMapper.entityToResponse(horario);
    }

    @Override
    public void eliminar(Long id) {
        Horario horario =  obtenerHorarioOException(id);

        log.info("Eliminando horario con id: {}", id);
        horarioRepository.delete(horario);
        log.info("Horario con id {} eliminado", id);
    }

    private Horario obtenerHorarioOException(Long id) {
        log.info("Buscando horarios con id: {}", id);
        return horarioRepository.findById(id).orElseThrow(() ->
                new RecursoNoEncontradoException("Horario no encontrado con el id: " + id));
    }

    private void validarCoherenciaHoras(String horaInicio, String horaFin) {
        LocalTime inicio = LocalTime.parse(horaInicio);
        LocalTime fin = LocalTime.parse(horaFin);

        if(!inicio.isBefore(fin)) {
            throw new IllegalArgumentException("La hora de inicio (" + horaInicio +
                    ") debe ser anterior a la hora de fin (" + horaFin + ")");
        }
    }

    private void validarTraslapes(Horario horario, Long id) {
        Long idGrupo = horario.getGrupo().getId();
        Long idAula = horario.getGrupo().getAula().getId();
        String periodo = horario.getGrupo().getPeriodo();
        DiasSemana dia = horario.getDia();
        String horaInicio = horario.getHoraInicio();
        String horaFin = horario.getHoraFin();

        boolean existeTraslapeGrupo;
        boolean existeTraslapeAula;

        if(id == null) {
            existeTraslapeGrupo = horarioRepository.existeTraslapePorGrupo(idGrupo, dia, horaInicio, horaFin);
            existeTraslapeAula = horarioRepository.existeTraslapePorAula(idAula, periodo, dia, horaInicio, horaFin);
        } else {
            existeTraslapeGrupo = horarioRepository.existeTraslapePorGrupoActualizado(idGrupo, dia, horaInicio, horaFin, id);
            existeTraslapeAula = horarioRepository.existeTraslapePorAulaActualizado(idAula, periodo, dia, horaInicio, horaFin, id);
        }

        if(existeTraslapeGrupo) {
            throw new IllegalArgumentException("El grupo ya tiene clases asignadas que se empalman en este horario.");
        }

        if(existeTraslapeAula) {
            throw new IllegalArgumentException("El aula " + horario.getGrupo().getAula().getNombre() + " ya esta ocupada en ese horario para este periodo.");
        }
    }
}
