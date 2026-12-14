package com.veterinaria.usuarios;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * Verifica que los hash BCrypt de data.sql correspondan a las credenciales de prueba documentadas.
 */
class DatosEjemploTest {

    @ParameterizedTest
    @CsvSource({
            "admin@vetclinica.com, Admin123*, ADMIN",
            "recepcion@vetclinica.com, Recepcion123*, RECEPCIONISTA",
            "laura.gomez@vetclinica.com, Veterinario123*, VETERINARIO"
    })
    void elHashDeCadaUsuarioCorrespondeASuContrasena(String correo, String contrasena, String rol) throws IOException {
        String sql;
        try (InputStream entrada = getClass().getResourceAsStream("/data.sql")) {
            sql = new String(entrada.readAllBytes(), StandardCharsets.UTF_8);
        }
        Matcher fila = Pattern.compile("'" + Pattern.quote(correo) + "',\\s*'(\\$2a\\$10\\$[^']+)', '(\\w+)'")
                .matcher(sql);

        assertThat(fila.find()).as("fila de %s en data.sql", correo).isTrue();
        assertThat(new BCryptPasswordEncoder().matches(contrasena, fila.group(1))).isTrue();
        assertThat(fila.group(2)).isEqualTo(rol);
    }
}
