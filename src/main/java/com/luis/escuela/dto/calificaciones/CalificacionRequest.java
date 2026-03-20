package com.luis.escuela.dto.calificaciones;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record CalificacionRequest(
        @NotNull(message = "El id de la inscripción es requerido")
        @Positive(message = "El id de la inscripción debe ser positivo")
        Long idInscripcion,

        @NotNull(message = "La calificación es requerida")
        @DecimalMin(value = "0.0", inclusive = true, message = "La calificación no puede ser negativa")
        @DecimalMax(value = "10.0", inclusive = true, message = "La calificación no puede ser mayor a 10.0")
        BigDecimal calificacion
) {
}
