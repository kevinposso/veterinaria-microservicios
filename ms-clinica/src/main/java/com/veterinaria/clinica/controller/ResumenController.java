package com.veterinaria.clinica.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.veterinaria.clinica.dto.ResumenResponse;
import com.veterinaria.clinica.service.ResumenService;

@RestController
@RequestMapping("/api/clinica/resumen")
public class ResumenController {

    private final ResumenService resumenService;

    public ResumenController(ResumenService resumenService) {
        this.resumenService = resumenService;
    }

    @GetMapping
    public ResumenResponse obtener() {
        return resumenService.obtener();
    }
}
