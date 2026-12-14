package com.veterinaria.frontend.config;

import org.springframework.web.servlet.FlashMap;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.support.RequestContextUtils;

import com.veterinaria.frontend.dto.UsuarioSesion;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * Exige un usuario en sesion para todas las paginas y reserva la administracion
 * de usuarios al rol ADMIN.
 */
public class SesionInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        HttpSession session = request.getSession(false);
        UsuarioSesion usuario = session != null ? (UsuarioSesion) session.getAttribute(UsuarioSesion.ATRIBUTO) : null;
        if (usuario == null) {
            return redirigir(request, response, "/login", "Inicie sesión para continuar.");
        }
        String ruta = request.getRequestURI().substring(request.getContextPath().length());
        if (ruta.startsWith("/usuarios") && !usuario.esAdmin()) {
            return redirigir(request, response, "/", "Solo un administrador puede gestionar usuarios.");
        }
        return true;
    }

    private boolean redirigir(HttpServletRequest request, HttpServletResponse response, String destino,
            String mensaje) throws Exception {
        FlashMap flash = RequestContextUtils.getOutputFlashMap(request);
        flash.put("error", mensaje);
        RequestContextUtils.saveOutputFlashMap(destino, request, response);
        response.sendRedirect(request.getContextPath() + destino);
        return false;
    }
}
