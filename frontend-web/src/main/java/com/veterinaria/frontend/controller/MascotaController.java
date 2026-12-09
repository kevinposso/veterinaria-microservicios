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

import com.veterinaria.frontend.dto.MascotaDto;
import com.veterinaria.frontend.exception.ApiException;
import com.veterinaria.frontend.service.MascotaService;

@Controller
@RequestMapping("/mascotas")
public class MascotaController {

    private static final String FORMULARIO = "mascotas/formulario";
    private static final String REDIRECCION_LISTA = "redirect:/mascotas";

    private final MascotaService mascotaService;

    public MascotaController(MascotaService mascotaService) {
        this.mascotaService = mascotaService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("mascotas", mascotaService.listar());
        return "mascotas/lista";
    }

    @GetMapping("/nueva")
    public String nueva(Model model) {
        model.addAttribute("mascota", new MascotaDto());
        return FORMULARIO;
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model, RedirectAttributes redirect) {
        try {
            model.addAttribute("mascota", mascotaService.obtener(id));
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
    public String guardar(@ModelAttribute("mascota") MascotaDto mascota, BindingResult resultado, Model model,
            RedirectAttributes redirect) {
        if (resultado.hasErrors()) {
            return FORMULARIO;
        }
        boolean nueva = mascota.getId() == null;
        try {
            MascotaDto guardada = mascotaService.guardar(mascota);
            redirect.addFlashAttribute("exito", "Mascota '" + guardada.getNombre() + "' "
                    + (nueva ? "registrada" : "actualizada") + " correctamente.");
            return REDIRECCION_LISTA;
        } catch (ApiException ex) {
            ErroresFormulario.aplicar(ex, mascota, resultado, model);
            return FORMULARIO;
        }
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            mascotaService.eliminar(id);
            redirect.addFlashAttribute("exito", "Mascota eliminada correctamente.");
        } catch (ApiException ex) {
            if (ex.esServicioCaido()) {
                throw ex;
            }
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return REDIRECCION_LISTA;
    }
}
