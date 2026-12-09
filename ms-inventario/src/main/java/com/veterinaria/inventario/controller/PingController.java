package com.veterinaria.inventario.controller;

import java.time.LocalDateTime;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/inventario")
public class PingController {

    @Value("${spring.application.name}")
    private String servicio;

    @GetMapping("/ping")
    public Map<String, Object> ping() {
        return Map.of(
                "servicio", servicio,
                "estado", "OK",
                "fecha", LocalDateTime.now().toString());
    }
}
