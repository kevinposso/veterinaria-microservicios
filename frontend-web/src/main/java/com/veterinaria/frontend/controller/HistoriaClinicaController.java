package com.veterinaria.frontend.controller;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.veterinaria.frontend.dto.HistoriaClinicaDto;
import com.veterinaria.frontend.dto.MedicamentoDto;
import com.veterinaria.frontend.exception.ApiException;
import com.veterinaria.frontend.service.HistoriaClinicaService;
import com.veterinaria.frontend.service.MascotaService;
import com.veterinaria.frontend.service.MedicamentoService;

@Controller
@RequestMapping("/historias")
public class HistoriaClinicaController {

    private static final String FORMULARIO = "historias/formulario";
    private static final String REDIRECCION_LISTA = "redirect:/historias";

    private final HistoriaClinicaService historiaService;
    private final MascotaService mascotaService;
    private final MedicamentoService medicamentoService;

    public HistoriaClinicaController(HistoriaClinicaService historiaService, MascotaService mascotaService,
            MedicamentoService medicamentoService) {
        this.historiaService = historiaService;
        this.mascotaService = mascotaService;
        this.medicamentoService = medicamentoService;
    }

    @GetMapping
    public String listar(@RequestParam(required = false) Long mascotaId, Model model) {
        model.addAttribute("historias", mascotaId == null
                ? historiaService.listar()
                : historiaService.listarPorMascota(mascotaId));
        model.addAttribute("mascotas", mascotaService.listar());
        model.addAttribute("mascotaId", mascotaId);
        cargarMedicamentos(model);
        return "historias/lista";
    }

    @GetMapping("/nueva")
    public String nueva(Model model) {
        HistoriaClinicaDto historia = new HistoriaClinicaDto();
        historia.setFecha(LocalDate.now());
        model.addAttribute("historia", historia);
        cargarCatalogos(model);
        return FORMULARIO;
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute("historia") HistoriaClinicaDto historia, BindingResult resultado,
            Model model, RedirectAttributes redirect) {
        if (resultado.hasErrors()) {
            cargarCatalogos(model);
            return FORMULARIO;
        }
        try {
            HistoriaClinicaDto creada = historiaService.crear(historia);
            String mensaje = "Historia clínica registrada correctamente"
                    + (creada.getMascotaNombre() != null ? " para " + creada.getMascotaNombre() : "") + ".";
            redirect.addFlashAttribute("exito", mensaje);
            return REDIRECCION_LISTA;
        } catch (ApiException ex) {
            ErroresFormulario.aplicar(ex, historia, resultado, model);
            cargarCatalogos(model);
            return FORMULARIO;
        }
    }

    private void cargarCatalogos(Model model) {
        model.addAttribute("mascotas", mascotaService.listar());
        cargarMedicamentos(model);
    }

    private void cargarMedicamentos(Model model) {
        List<MedicamentoDto> medicamentos = List.of();
        try {
            medicamentos = medicamentoService.listar();
        } catch (ApiException ex) {
            model.addAttribute("error", "No se pudo cargar el inventario: " + ex.getMessage());
        }
        Map<Long, String> medicamentosPorId = new LinkedHashMap<>();
        medicamentos.forEach(m -> medicamentosPorId.put(m.getId(), m.getNombre()));
        model.addAttribute("medicamentos", medicamentos);
        model.addAttribute("medicamentosPorId", medicamentosPorId);
    }
}
