package com.veterinaria.frontend.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.veterinaria.frontend.service.HistoriaClinicaService;
import com.veterinaria.frontend.service.MascotaService;

/**
 * Consulta de historia clinica. El registro (con medicamento de ms-inventario)
 * se agrega cuando ese servicio este disponible.
 */
@Controller
@RequestMapping("/historias")
public class HistoriaClinicaController {

    private final HistoriaClinicaService historiaService;
    private final MascotaService mascotaService;

    public HistoriaClinicaController(HistoriaClinicaService historiaService, MascotaService mascotaService) {
        this.historiaService = historiaService;
        this.mascotaService = mascotaService;
    }

    @GetMapping
    public String listar(@RequestParam(required = false) Long mascotaId, Model model) {
        model.addAttribute("historias", mascotaId == null
                ? historiaService.listar()
                : historiaService.listarPorMascota(mascotaId));
        model.addAttribute("mascotas", mascotaService.listar());
        model.addAttribute("mascotaId", mascotaId);
        return "historias/lista";
    }
}
