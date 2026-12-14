package com.veterinaria.usuarios.mapper;

import org.springframework.stereotype.Component;

import com.veterinaria.usuarios.dto.LoginResponse;
import com.veterinaria.usuarios.dto.UsuarioRequest;
import com.veterinaria.usuarios.dto.UsuarioResponse;
import com.veterinaria.usuarios.entity.Usuario;

/**
 * Convierte entre la entidad y los DTOs. La contraseña no se mapea aqui:
 * el servicio la cifra con BCrypt antes de guardarla.
 */
@Component
public class UsuarioMapper {

    public Usuario toEntity(UsuarioRequest request) {
        Usuario usuario = new Usuario();
        updateEntity(usuario, request);
        return usuario;
    }

    public void updateEntity(Usuario usuario, UsuarioRequest request) {
        usuario.setNombre(request.nombre().trim());
        usuario.setCorreo(request.correo().trim().toLowerCase());
        usuario.setRol(request.rol());
        usuario.setActivo(request.activo() == null || request.activo());
    }

    public UsuarioResponse toResponse(Usuario usuario) {
        return new UsuarioResponse(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getCorreo(),
                usuario.getRol(),
                usuario.isActivo());
    }

    public LoginResponse toLoginResponse(Usuario usuario) {
        return new LoginResponse(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getCorreo(),
                usuario.getRol());
    }
}
