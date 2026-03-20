package com.luis.escuela.dto.aulas;

import jakarta.validation.constraints.*;

public record AulaRequest(
        @NotBlank(message = "El nombre es requerido")
        @Size(min= 3, max = 30, message = "El nombre debe tener entre 3 y 30 caracteres")
        String nombre,

        @NotNull(message = "La capacidad es requerida")
        @Positive(message = "La capacidad debe ser positiva")
        Integer capacidad) {
}
