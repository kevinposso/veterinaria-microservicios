package com.veterinaria.frontend.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Paginas reservadas para modulos que aun no estan implementados.
 */
@Controller
public class EnConstruccionController {

    @GetMapping("/login")
    public String login(Model model) {
        model.addAttribute("menu", "login");
        model.addAttribute("titulo", "Iniciar sesión");
        model.addAttribute("descripcion",
                "Aquí se iniciará sesión con los usuarios de ms-usuarios (roles ADMIN, RECEPCIONISTA y VETERINARIO).");
        return "en-construccion";
    }
}
