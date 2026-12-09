package com.veterinaria.frontend.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.veterinaria.frontend.dto.VeterinarioDto;
import com.veterinaria.frontend.exception.ApiException;
import com.veterinaria.frontend.service.VeterinarioService;

@Controller
@RequestMapping("/veterinarios")
public class VeterinarioController {

    private static final String FORMULARIO = "veterinarios/formulario";
    private static final String REDIRECCION_LISTA = "redirect:/veterinarios";

    private final VeterinarioService veterinarioService;

    public VeterinarioController(VeterinarioService veterinarioService) {
        this.veterinarioService = veterinarioService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("veterinarios", veterinarioService.listar());
        return "veterinarios/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("veterinario", new VeterinarioDto());
        return FORMULARIO;
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model, RedirectAttributes redirect) {
        try {
            model.addAttribute("veterinario", veterinarioService.obtener(id));
            return FORMULARIO;
        } catch (ApiException ex) {
            if (!ex.esNoEncontrado()) {
                throw ex;
            }
            redirect.addFlashAttribute("error", ex.getMessage());
            return REDIRECCION_LISTA;
        }
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute("veterinario") VeterinarioDto veterinario, BindingResult resultado,
            Model model, RedirectAttributes redirect) {
        if (resultado.hasErrors()) {
            return FORMULARIO;
        }
        boolean nuevo = veterinario.getId() == null;
        try {
            VeterinarioDto guardado = veterinarioService.guardar(veterinario);
            redirect.addFlashAttribute("exito", "Veterinario '" + guardado.getNombre() + "' "
                    + (nuevo ? "registrado" : "actualizado") + " correctamente.");
            return REDIRECCION_LISTA;
        } catch (ApiException ex) {
            ErroresFormulario.aplicar(ex, veterinario, resultado, model);
            return FORMULARIO;
        }
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            veterinarioService.eliminar(id);
            redirect.addFlashAttribute("exito", "Veterinario eliminado correctamente.");
        } catch (ApiException ex) {
            if (ex.esServicioCaido()) {
                throw ex;
            }
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return REDIRECCION_LISTA;
    }
}
