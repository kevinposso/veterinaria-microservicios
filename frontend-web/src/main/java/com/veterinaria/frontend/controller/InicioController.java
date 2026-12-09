package com.veterinaria.frontend.controller;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.Locale;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.veterinaria.frontend.dto.CitaDto;
import com.veterinaria.frontend.service.CitaService;
import com.veterinaria.frontend.service.ResumenService;

@Controller
public class InicioController {

    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("EEEE d 'de' MMMM 'de' yyyy", new Locale("es", "CO"));

    private final ResumenService resumenService;
    private final CitaService citaService;

    public InicioController(ResumenService resumenService, CitaService citaService) {
        this.resumenService = resumenService;
        this.citaService = citaService;
    }

    @GetMapping("/")
    public String inicio(Model model) {
        LocalDateTime ahora = LocalDateTime.now();
        String fechaHoy = ahora.format(FORMATO_FECHA);
        model.addAttribute("fechaHoy", Character.toUpperCase(fechaHoy.charAt(0)) + fechaHoy.substring(1));
        model.addAttribute("resumen", resumenService.obtener());
        model.addAttribute("proximasCitas", citaService.listar().stream()
                .filter(c -> "PROGRAMADA".equals(c.getEstado()) && c.getFechaHora().isAfter(ahora))
                .sorted(Comparator.comparing(CitaDto::getFechaHora))
                .limit(5)
                .toList());
        return "index";
    }
}
