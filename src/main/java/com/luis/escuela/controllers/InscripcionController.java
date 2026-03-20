package com.luis.escuela.controllers;

import com.luis.escuela.dto.inscripciones.InscripcionRequest;
import com.luis.escuela.dto.inscripciones.InscripcionResponse;
import com.luis.escuela.services.inscripciones.InscripcionService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/inscripciones")
public class InscripcionController extends CommonController <InscripcionRequest, InscripcionResponse, InscripcionService>{
    public InscripcionController(InscripcionService service) {
        super(service);
    }
}
