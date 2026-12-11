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

import com.veterinaria.frontend.dto.MedicamentoDto;
import com.veterinaria.frontend.exception.ApiException;
import com.veterinaria.frontend.service.MedicamentoService;

@Controller
@RequestMapping("/medicamentos")
public class MedicamentoController {

    private static final String FORMULARIO = "medicamentos/formulario";
    private static final String REDIRECCION_LISTA = "redirect:/medicamentos";

    private final MedicamentoService medicamentoService;

    public MedicamentoController(MedicamentoService medicamentoService) {
        this.medicamentoService = medicamentoService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("medicamentos", medicamentoService.listar());
        return "medicamentos/lista";
    }

    @GetMapping("/nueva")
    public String nueva(Model model) {
        model.addAttribute("medicamento", new MedicamentoDto());
        return FORMULARIO;
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute("medicamento") MedicamentoDto medicamento, BindingResult resultado,
            Model model, RedirectAttributes redirect) {
        if (resultado.hasErrors()) {
            return FORMULARIO;
        }
        try {
            MedicamentoDto guardado = medicamentoService.crear(medicamento);
            redirect.addFlashAttribute("exito",
                    "Medicamento '" + guardado.getNombre() + "' registrado correctamente.");
            return REDIRECCION_LISTA;
        } catch (ApiException ex) {
            ErroresFormulario.aplicar(ex, medicamento, resultado, model);
            return FORMULARIO;
        }
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            medicamentoService.eliminar(id);
            redirect.addFlashAttribute("exito", "Medicamento eliminado correctamente.");
        } catch (ApiException ex) {
            if (ex.esServicioCaido()) {
                throw ex;
            }
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return REDIRECCION_LISTA;
    }
}
