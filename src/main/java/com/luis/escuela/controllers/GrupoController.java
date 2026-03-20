package com.luis.escuela.controllers;

import com.luis.escuela.dto.grupos.GrupoRequest;
import com.luis.escuela.dto.grupos.GrupoResponse;
import com.luis.escuela.services.grupos.GrupoService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/grupos")
public class GrupoController extends CommonController <GrupoRequest, GrupoResponse, GrupoService>{
    public GrupoController(GrupoService service) {
        super(service);
    }
}
