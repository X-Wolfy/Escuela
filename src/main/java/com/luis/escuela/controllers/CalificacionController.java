package com.luis.escuela.controllers;

import com.luis.escuela.dto.calificaciones.CalificacionRequest;
import com.luis.escuela.dto.calificaciones.CalificacionResponse;
import com.luis.escuela.services.calificaciones.CalificacionService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/calificaciones")
public class CalificacionController extends CommonController<CalificacionRequest, CalificacionResponse, CalificacionService> {
    public CalificacionController(CalificacionService service) {
        super(service);
    }
}
