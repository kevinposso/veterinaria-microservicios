package com.veterinaria.frontend.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.veterinaria.frontend.dto.CitaDto;
import com.veterinaria.frontend.exception.ApiException;
import com.veterinaria.frontend.service.CitaService;
import com.veterinaria.frontend.service.MascotaService;
import com.veterinaria.frontend.service.VeterinarioService;

@Controller
@RequestMapping("/citas")
public class CitaController {

    private static final String FORMULARIO = "citas/formulario";
    private static final String REDIRECCION_LISTA = "redirect:/citas";

    private final CitaService citaService;
    private final MascotaService mascotaService;
    private final VeterinarioService veterinarioService;

    public CitaController(CitaService citaService, MascotaService mascotaService,
            VeterinarioService veterinarioService) {
        this.citaService = citaService;
        this.mascotaService = mascotaService;
        this.veterinarioService = veterinarioService;
    }

    @GetMapping
    public String listar(@RequestParam(required = false) Long veterinarioId, Model model) {
        model.addAttribute("citas", veterinarioId == null
                ? citaService.listar()
                : citaService.listarPorVeterinario(veterinarioId));
        model.addAttribute("veterinarios", veterinarioService.listar());
        model.addAttribute("veterinarioId", veterinarioId);
        return "citas/lista";
    }

    @GetMapping("/nueva")
    public String nueva(Model model) {
        model.addAttribute("cita", new CitaDto());
        return formulario(model);
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model, RedirectAttributes redirect) {
        try {
            model.addAttribute("cita", citaService.obtener(id));
            return formulario(model);
        } catch (ApiException ex) {
            if (!ex.esNoEncontrado()) {
                throw ex;
            }
            redirect.addFlashAttribute("error", ex.getMessage());
            return REDIRECCION_LISTA;
        }
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute("cita") CitaDto cita, BindingResult resultado, Model model,
            RedirectAttributes redirect) {
        if (resultado.hasErrors()) {
            return formulario(model);
        }
        boolean nueva = cita.getId() == null;
        try {
            CitaDto guardada = citaService.guardar(cita);
            redirect.addFlashAttribute("exito", "Cita de " + guardada.getMascotaNombre() + " "
                    + (nueva ? "registrada" : "actualizada") + " correctamente.");
            return REDIRECCION_LISTA;
        } catch (ApiException ex) {
            ErroresFormulario.aplicar(ex, cita, resultado, model);
            return formulario(model);
        }
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            citaService.eliminar(id);
            redirect.addFlashAttribute("exito", "Cita eliminada correctamente.");
        } catch (ApiException ex) {
            if (ex.esServicioCaido()) {
                throw ex;
            }
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return REDIRECCION_LISTA;
    }

    private String formulario(Model model) {
        model.addAttribute("mascotas", mascotaService.listar());
        model.addAttribute("veterinarios", veterinarioService.listar());
        model.addAttribute("estados", CitaDto.ESTADOS);
        return FORMULARIO;
    }
}
