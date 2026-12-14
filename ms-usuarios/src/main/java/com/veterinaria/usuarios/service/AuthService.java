package com.veterinaria.usuarios.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.veterinaria.usuarios.dto.LoginRequest;
import com.veterinaria.usuarios.dto.LoginResponse;
import com.veterinaria.usuarios.entity.Usuario;
import com.veterinaria.usuarios.exception.CredencialesInvalidasException;
import com.veterinaria.usuarios.mapper.UsuarioMapper;
import com.veterinaria.usuarios.repository.UsuarioRepository;

@Service
@Transactional(readOnly = true)
public class AuthService {

    /** Mismo mensaje para correo inexistente y contraseña errada: no revela que correos existen. */
    private static final String CREDENCIALES_INVALIDAS = "Correo o contraseña incorrectos";

    private final UsuarioRepository usuarioRepository;
    private final UsuarioMapper mapper;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UsuarioRepository usuarioRepository, UsuarioMapper mapper, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.mapper = mapper;
        this.passwordEncoder = passwordEncoder;
    }

    public LoginResponse login(LoginRequest request) {
        Usuario usuario = usuarioRepository.findByCorreoIgnoreCase(request.correo().trim().toLowerCase())
                .orElseThrow(() -> new CredencialesInvalidasException(CREDENCIALES_INVALIDAS));
        if (!passwordEncoder.matches(request.contrasena(), usuario.getContrasena())) {
            throw new CredencialesInvalidasException(CREDENCIALES_INVALIDAS);
        }
        if (!usuario.isActivo()) {
            throw new CredencialesInvalidasException("El usuario está inactivo");
        }
        return mapper.toLoginResponse(usuario);
    }
}
