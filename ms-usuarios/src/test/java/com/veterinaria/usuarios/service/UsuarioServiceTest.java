package com.veterinaria.usuarios.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.veterinaria.usuarios.dto.UsuarioRequest;
import com.veterinaria.usuarios.dto.UsuarioResponse;
import com.veterinaria.usuarios.entity.Rol;
import com.veterinaria.usuarios.entity.Usuario;
import com.veterinaria.usuarios.exception.ConflictoException;
import com.veterinaria.usuarios.exception.RecursoNoEncontradoException;
import com.veterinaria.usuarios.exception.SolicitudInvalidaException;
import com.veterinaria.usuarios.mapper.UsuarioMapper;
import com.veterinaria.usuarios.repository.UsuarioRepository;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository repository;

    private final PasswordEncoder encoder = new BCryptPasswordEncoder(4);

    private UsuarioService service;

    @BeforeEach
    void setUp() {
        service = new UsuarioService(repository, new UsuarioMapper(), encoder);
    }

    @Test
    void crearGuardaLaContrasenaCifradaConBCrypt() {
        when(repository.existsByCorreoIgnoreCase("admin@vet.com")).thenReturn(false);
        when(repository.save(any(Usuario.class))).thenAnswer(inv -> {
            Usuario u = inv.getArgument(0);
            u.setId(1L);
            return u;
        });

        UsuarioResponse creado = service.crear(
                new UsuarioRequest("Admin", " Admin@Vet.com ", "Admin123*", Rol.ADMIN, null));

        ArgumentCaptor<Usuario> guardado = ArgumentCaptor.forClass(Usuario.class);
        verify(repository).save(guardado.capture());
        assertThat(guardado.getValue().getContrasena()).startsWith("$2a$").isNotEqualTo("Admin123*");
        assertThat(encoder.matches("Admin123*", guardado.getValue().getContrasena())).isTrue();
        assertThat(creado.id()).isEqualTo(1L);
        assertThat(creado.correo()).isEqualTo("admin@vet.com");
        assertThat(creado.rol()).isEqualTo(Rol.ADMIN);
        assertThat(creado.activo()).isTrue();
    }

    @Test
    void crearConCorreoDuplicadoLanzaConflicto() {
        when(repository.existsByCorreoIgnoreCase("admin@vet.com")).thenReturn(true);

        assertThatThrownBy(() -> service.crear(
                new UsuarioRequest("Admin", "admin@vet.com", "Admin123*", Rol.ADMIN, true)))
                .isInstanceOf(ConflictoException.class)
                .hasMessage("Ya existe un usuario con el correo admin@vet.com");
        verify(repository, never()).save(any());
    }

    @Test
    void crearSinContrasenaEsSolicitudInvalida() {
        assertThatThrownBy(() -> service.crear(
                new UsuarioRequest("Admin", "admin@vet.com", "  ", Rol.ADMIN, true)))
                .isInstanceOf(SolicitudInvalidaException.class)
                .hasMessage("La contraseña es obligatoria")
                .extracting("campo").isEqualTo("contrasena");
        verify(repository, never()).save(any());
    }

    @Test
    void crearConContrasenaCortaEsSolicitudInvalida() {
        assertThatThrownBy(() -> service.crear(
                new UsuarioRequest("Admin", "admin@vet.com", "corta", Rol.ADMIN, true)))
                .isInstanceOf(SolicitudInvalidaException.class)
                .hasMessage("La contraseña debe tener al menos 8 caracteres");
        verify(repository, never()).save(any());
    }

    @Test
    void actualizarSinContrasenaConservaElHashActual() {
        Usuario existente = usuario(5L, "Ana", "ana@vet.com", encoder.encode("Original1*"), Rol.RECEPCIONISTA);
        String hashAnterior = existente.getContrasena();
        when(repository.findById(5L)).thenReturn(Optional.of(existente));
        when(repository.existsByCorreoIgnoreCaseAndIdNot("ana@vet.com", 5L)).thenReturn(false);

        UsuarioResponse actualizado = service.actualizar(5L,
                new UsuarioRequest("Ana María", "ana@vet.com", null, Rol.VETERINARIO, false));

        assertThat(existente.getContrasena()).isEqualTo(hashAnterior);
        assertThat(actualizado.nombre()).isEqualTo("Ana María");
        assertThat(actualizado.rol()).isEqualTo(Rol.VETERINARIO);
        assertThat(actualizado.activo()).isFalse();
    }

    @Test
    void actualizarConContrasenaNuevaLaVuelveACifrar() {
        Usuario existente = usuario(5L, "Ana", "ana@vet.com", encoder.encode("Original1*"), Rol.RECEPCIONISTA);
        when(repository.findById(5L)).thenReturn(Optional.of(existente));
        when(repository.existsByCorreoIgnoreCaseAndIdNot("ana@vet.com", 5L)).thenReturn(false);

        service.actualizar(5L, new UsuarioRequest("Ana", "ana@vet.com", "Nueva123*", Rol.RECEPCIONISTA, true));

        assertThat(encoder.matches("Nueva123*", existente.getContrasena())).isTrue();
    }

    @Test
    void actualizarConCorreoDeOtroUsuarioLanzaConflicto() {
        when(repository.findById(5L)).thenReturn(Optional.of(
                usuario(5L, "Ana", "ana@vet.com", "hash", Rol.RECEPCIONISTA)));
        when(repository.existsByCorreoIgnoreCaseAndIdNot("admin@vet.com", 5L)).thenReturn(true);

        assertThatThrownBy(() -> service.actualizar(5L,
                new UsuarioRequest("Ana", "admin@vet.com", null, Rol.RECEPCIONISTA, true)))
                .isInstanceOf(ConflictoException.class);
    }

    @Test
    void obtenerUsuarioInexistenteLanzaNoEncontrado() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.obtener(99L))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessage("Usuario con id 99 no existe");
    }

    @Test
    void eliminarUsuarioInexistenteLanzaNoEncontrado() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.eliminar(99L)).isInstanceOf(RecursoNoEncontradoException.class);
        verify(repository, never()).delete(any());
    }

    static Usuario usuario(Long id, String nombre, String correo, String hash, Rol rol) {
        Usuario u = new Usuario();
        u.setId(id);
        u.setNombre(nombre);
        u.setCorreo(correo);
        u.setContrasena(hash);
        u.setRol(rol);
        u.setActivo(true);
        return u;
    }
}
