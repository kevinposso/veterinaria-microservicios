package com.veterinaria.frontend.service;

import java.util.List;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import com.veterinaria.frontend.dto.UsuarioDto;

@Service
public class UsuarioService {

    private static final String RUTA = "/api/usuarios";

    private final RestClient restClient;

    public UsuarioService(RestClient gatewayRestClient) {
        this.restClient = gatewayRestClient;
    }

    public List<UsuarioDto> listar() {
        return restClient.get().uri(RUTA)
                .retrieve()
                .body(new ParameterizedTypeReference<List<UsuarioDto>>() { });
    }

    public UsuarioDto obtener(Long id) {
        return restClient.get().uri(RUTA + "/{id}", id).retrieve().body(UsuarioDto.class);
    }

    public UsuarioDto guardar(UsuarioDto usuario) {
        if (usuario.getId() == null) {
            return restClient.post().uri(RUTA).body(usuario).retrieve().body(UsuarioDto.class);
        }
        return restClient.put().uri(RUTA + "/{id}", usuario.getId()).body(usuario)
                .retrieve().body(UsuarioDto.class);
    }

    public void eliminar(Long id) {
        restClient.delete().uri(RUTA + "/{id}", id).retrieve().toBodilessEntity();
    }
}
