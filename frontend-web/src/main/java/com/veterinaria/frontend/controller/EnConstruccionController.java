package com.veterinaria.frontend.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Paginas reservadas para modulos que aun no estan implementados.
 */
@Controller
public class EnConstruccionController {

    @GetMapping("/medicamentos")
    public String medicamentos(Model model) {
        model.addAttribute("menu", "medicamentos");
        model.addAttribute("titulo", "Medicamentos");
        model.addAttribute("descripcion",
                "Aquí se gestionará el inventario de medicamentos (ms-inventario): registro, stock y descuentos "
                        + "automáticos al registrar una historia clínica.");
        return "en-construccion";
    }

    @GetMapping("/login")
    public String login(Model model) {
        model.addAttribute("menu", "login");
        model.addAttribute("titulo", "Iniciar sesión");
        model.addAttribute("descripcion",
                "Aquí se iniciará sesión con los usuarios de ms-usuarios (roles ADMIN, RECEPCIONISTA y VETERINARIO).");
        return "en-construccion";
    }
}
