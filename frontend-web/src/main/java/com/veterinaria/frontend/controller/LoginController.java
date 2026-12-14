package com.veterinaria.frontend.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.veterinaria.frontend.dto.LoginDto;
import com.veterinaria.frontend.dto.UsuarioSesion;
import com.veterinaria.frontend.exception.ApiException;
import com.veterinaria.frontend.service.AuthService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Controller
public class LoginController {

    private static final String VISTA = "login";

    private final AuthService authService;

    public LoginController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/login")
    public String formulario(HttpSession session, Model model) {
        if (session.getAttribute(UsuarioSesion.ATRIBUTO) != null) {
            return "redirect:/";
        }
        model.addAttribute("login", new LoginDto());
        return VISTA;
    }

    @PostMapping("/login")
    public String ingresar(@ModelAttribute("login") LoginDto login, BindingResult resultado,
            HttpServletRequest request, Model model) {
        try {
            UsuarioSesion usuario = authService.login(login);
            // Nueva sesion tras autenticarse para evitar la fijacion de sesion
            request.getSession().invalidate();
            request.getSession(true).setAttribute(UsuarioSesion.ATRIBUTO, usuario);
            return "redirect:/";
        } catch (ApiException ex) {
            if (ex.getStatus() == 401) {
                model.addAttribute("error", ex.getMessage());
            } else {
                ErroresFormulario.aplicar(ex, login, resultado, model);
            }
            login.setContrasena(null);
            return VISTA;
        }
    }

    @PostMapping("/logout")
    public String salir(HttpSession session, RedirectAttributes redirect) {
        session.invalidate();
        redirect.addFlashAttribute("exito", "Sesión cerrada correctamente.");
        return "redirect:/login";
    }
}
