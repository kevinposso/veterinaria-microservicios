package com.veterinaria.frontend.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.veterinaria.frontend.dto.UsuarioDto;
import com.veterinaria.frontend.dto.UsuarioSesion;
import com.veterinaria.frontend.exception.ApiException;
import com.veterinaria.frontend.service.UsuarioService;

import jakarta.servlet.http.HttpSession;

/**
 * Administracion de usuarios. Solo el rol ADMIN llega aqui (ver SesionInterceptor).
 */
@Controller
@RequestMapping("/usuarios")
public class UsuarioController {

    private static final String FORMULARIO = "usuarios/formulario";
    private static final String REDIRECCION_LISTA = "redirect:/usuarios";

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @ModelAttribute("roles")
    public List<String> roles() {
        return List.of("ADMIN", "RECEPCIONISTA", "VETERINARIO");
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("usuarios", usuarioService.listar());
        return "usuarios/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("usuario", new UsuarioDto());
        return FORMULARIO;
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model, RedirectAttributes redirect) {
        try {
            model.addAttribute("usuario", usuarioService.obtener(id));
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
    public String guardar(@ModelAttribute("usuario") UsuarioDto usuario, BindingResult resultado, Model model,
            HttpSession session, RedirectAttributes redirect) {
        if (resultado.hasErrors()) {
            return FORMULARIO;
        }
        if (usuario.getActivo() == null) {
            usuario.setActivo(Boolean.FALSE);
        }
        boolean nuevo = usuario.getId() == null;
        try {
            UsuarioDto guardado = usuarioService.guardar(usuario);
            actualizarSesionSiEsPropio(guardado, session);
            redirect.addFlashAttribute("exito", "Usuario '" + guardado.getNombre() + "' "
                    + (nuevo ? "registrado" : "actualizado") + " correctamente.");
            return REDIRECCION_LISTA;
        } catch (ApiException ex) {
            ErroresFormulario.aplicar(ex, usuario, resultado, model);
            usuario.setContrasena(null);
            return FORMULARIO;
        }
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id,
            @SessionAttribute(UsuarioSesion.ATRIBUTO) UsuarioSesion actual, RedirectAttributes redirect) {
        if (id.equals(actual.id())) {
            redirect.addFlashAttribute("error", "No puede eliminar su propio usuario mientras tiene la sesión abierta.");
            return REDIRECCION_LISTA;
        }
        try {
            usuarioService.eliminar(id);
            redirect.addFlashAttribute("exito", "Usuario eliminado correctamente.");
        } catch (ApiException ex) {
            if (ex.esServicioCaido()) {
                throw ex;
            }
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return REDIRECCION_LISTA;
    }

    /** Si el administrador edita su propia cuenta, refleja el cambio de nombre o rol en la sesion. */
    private void actualizarSesionSiEsPropio(UsuarioDto guardado, HttpSession session) {
        UsuarioSesion actual = (UsuarioSesion) session.getAttribute(UsuarioSesion.ATRIBUTO);
        if (actual != null && actual.id().equals(guardado.getId())) {
            session.setAttribute(UsuarioSesion.ATRIBUTO,
                    new UsuarioSesion(guardado.getId(), guardado.getNombre(), guardado.getCorreo(), guardado.getRol()));
        }
    }
}
