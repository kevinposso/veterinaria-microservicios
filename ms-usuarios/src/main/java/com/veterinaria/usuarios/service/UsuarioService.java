package com.veterinaria.usuarios.service;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.veterinaria.usuarios.dto.UsuarioRequest;
import com.veterinaria.usuarios.dto.UsuarioResponse;
import com.veterinaria.usuarios.entity.Usuario;
import com.veterinaria.usuarios.exception.ConflictoException;
import com.veterinaria.usuarios.exception.RecursoNoEncontradoException;
import com.veterinaria.usuarios.exception.SolicitudInvalidaException;
import com.veterinaria.usuarios.mapper.UsuarioMapper;
import com.veterinaria.usuarios.repository.UsuarioRepository;

@Service
@Transactional(readOnly = true)
public class UsuarioService {

    private static final int LONGITUD_MINIMA_CONTRASENA = 8;

    private final UsuarioRepository usuarioRepository;
    private final UsuarioMapper mapper;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, UsuarioMapper mapper,
            PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.mapper = mapper;
        this.passwordEncoder = passwordEncoder;
    }

    public List<UsuarioResponse> listar() {
        return usuarioRepository.findAllByOrderByNombreAsc().stream()
                .map(mapper::toResponse)
                .toList();
    }

    public UsuarioResponse obtener(Long id) {
        return mapper.toResponse(buscar(id));
    }

    @Transactional
    public UsuarioResponse crear(UsuarioRequest request) {
        if (request.contrasena() == null || request.contrasena().isBlank()) {
            throw new SolicitudInvalidaException("contrasena", "La contraseña es obligatoria");
        }
        validarLongitud(request.contrasena());
        if (usuarioRepository.existsByCorreoIgnoreCase(request.correo().trim().toLowerCase())) {
            throw correoDuplicado(request.correo());
        }
        Usuario usuario = mapper.toEntity(request);
        usuario.setContrasena(passwordEncoder.encode(request.contrasena()));
        return mapper.toResponse(usuarioRepository.save(usuario));
    }

    /**
     * Si la contraseña llega vacia se conserva la actual; si llega con valor se vuelve a cifrar.
     */
    @Transactional
    public UsuarioResponse actualizar(Long id, UsuarioRequest request) {
        Usuario usuario = buscar(id);
        boolean cambiaContrasena = request.contrasena() != null && !request.contrasena().isBlank();
        if (cambiaContrasena) {
            validarLongitud(request.contrasena());
        }
        if (usuarioRepository.existsByCorreoIgnoreCaseAndIdNot(request.correo().trim().toLowerCase(), id)) {
            throw correoDuplicado(request.correo());
        }
        mapper.updateEntity(usuario, request);
        if (cambiaContrasena) {
            usuario.setContrasena(passwordEncoder.encode(request.contrasena()));
        }
        return mapper.toResponse(usuario);
    }

    @Transactional
    public void eliminar(Long id) {
        usuarioRepository.delete(buscar(id));
    }

    private Usuario buscar(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario", id));
    }

    private void validarLongitud(String contrasena) {
        if (contrasena.length() < LONGITUD_MINIMA_CONTRASENA) {
            throw new SolicitudInvalidaException("contrasena",
                    "La contraseña debe tener al menos " + LONGITUD_MINIMA_CONTRASENA + " caracteres");
        }
    }

    private ConflictoException correoDuplicado(String correo) {
        return new ConflictoException("Ya existe un usuario con el correo " + correo.trim().toLowerCase());
    }
}
