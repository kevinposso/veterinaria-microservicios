package com.veterinaria.usuarios.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.veterinaria.usuarios.dto.LoginRequest;
import com.veterinaria.usuarios.dto.LoginResponse;
import com.veterinaria.usuarios.entity.Rol;
import com.veterinaria.usuarios.entity.Usuario;
import com.veterinaria.usuarios.exception.CredencialesInvalidasException;
import com.veterinaria.usuarios.mapper.UsuarioMapper;
import com.veterinaria.usuarios.repository.UsuarioRepository;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UsuarioRepository repository;

    private final PasswordEncoder encoder = new BCryptPasswordEncoder(4);

    private AuthService service;

    private Usuario admin;

    @BeforeEach
    void setUp() {
        service = new AuthService(repository, new UsuarioMapper(), encoder);
        admin = UsuarioServiceTest.usuario(1L, "Admin", "admin@vet.com", encoder.encode("Admin123*"), Rol.ADMIN);
    }

    @Test
    void loginConCredencialesCorrectasDevuelveElUsuario() {
        when(repository.findByCorreoIgnoreCase("admin@vet.com")).thenReturn(Optional.of(admin));

        LoginResponse respuesta = service.login(new LoginRequest(" Admin@Vet.com ", "Admin123*"));

        assertThat(respuesta).isEqualTo(new LoginResponse(1L, "Admin", "admin@vet.com", Rol.ADMIN));
    }

    @Test
    void loginConContrasenaIncorrectaEsCredencialInvalida() {
        when(repository.findByCorreoIgnoreCase("admin@vet.com")).thenReturn(Optional.of(admin));

        assertThatThrownBy(() -> service.login(new LoginRequest("admin@vet.com", "otra")))
                .isInstanceOf(CredencialesInvalidasException.class)
                .hasMessage("Correo o contraseña incorrectos");
    }

    @Test
    void loginConCorreoInexistenteDaElMismoMensaje() {
        when(repository.findByCorreoIgnoreCase("nadie@vet.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.login(new LoginRequest("nadie@vet.com", "Admin123*")))
                .isInstanceOf(CredencialesInvalidasException.class)
                .hasMessage("Correo o contraseña incorrectos");
    }

    @Test
    void loginDeUsuarioInactivoEsRechazado() {
        admin.setActivo(false);
        when(repository.findByCorreoIgnoreCase("admin@vet.com")).thenReturn(Optional.of(admin));

        assertThatThrownBy(() -> service.login(new LoginRequest("admin@vet.com", "Admin123*")))
                .isInstanceOf(CredencialesInvalidasException.class)
                .hasMessage("El usuario está inactivo");
    }
}
