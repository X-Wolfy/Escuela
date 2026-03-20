package com.luis.escuela.repositories;

import com.luis.escuela.entities.Horario;
import com.luis.escuela.enums.DiasSemana;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface HorarioRepository extends JpaRepository<Horario, Long> {
    boolean existsByGrupoId(Long id);

    @Query("SELECT CASE WHEN COUNT(h) > 0 THEN true ELSE false END FROM Horario h " +
            "WHERE h.grupo.id = :idGrupo AND h.dia = :dia " +
            "AND h.horaInicio < :horaFin AND h.horaFin > :horaInicio")
    boolean existeTraslapePorGrupo(@Param("idGrupo") Long idGrupo,
                                   @Param("dia") DiasSemana dia,
                                   @Param("horaInicio") String horaInicio,
                                   @Param("horaFin") String horaFin);

    @Query("SELECT CASE WHEN COUNT(h) > 0 THEN true ELSE false END FROM Horario h " +
            "WHERE h.grupo.aula.id = :idAula AND h.grupo.periodo = :periodo AND h.dia = :dia " +
            "AND h.horaInicio < :horaFin AND h.horaFin > :horaInicio")
    boolean existeTraslapePorAula(@Param("idAula") Long idAula,
                                  @Param("periodo") String periodo,
                                  @Param("dia") DiasSemana dia,
                                  @Param("horaInicio") String horaInicio,
                                  @Param("horaFin") String horaFin);

    @Query("SELECT CASE WHEN COUNT(h) > 0 THEN true ELSE false END FROM Horario h " +
            "WHERE h.grupo.id = :idGrupo AND h.dia = :dia " +
            "AND h.horaInicio < :horaFin AND h.horaFin > :horaInicio " +
            "AND h.id != :idHorario")
    boolean existeTraslapePorGrupoActualizado(@Param("idGrupo") Long idGrupo,
                                              @Param("dia") DiasSemana dia,
                                              @Param("horaInicio") String horaInicio,
                                              @Param("horaFin") String horaFin,
                                              @Param("idHorario") Long idHorario);

    @Query("SELECT CASE WHEN COUNT(h) > 0 THEN true ELSE false END FROM Horario h " +
            "WHERE h.grupo.aula.id = :idAula AND h.grupo.periodo = :periodo AND h.dia = :dia " +
            "AND h.horaInicio < :horaFin AND h.horaFin > :horaInicio " +
            "AND h.id != :idHorario")
    boolean existeTraslapePorAulaActualizado(@Param("idAula") Long idAula,
                                             @Param("periodo") String periodo,
                                             @Param("dia") DiasSemana dia,
                                             @Param("horaInicio") String horaInicio,
                                             @Param("horaFin") String horaFin,
                                             @Param("idHorario") Long idHorario);
}
