package com.veterinaria.frontend.service;

import java.util.List;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import com.veterinaria.frontend.dto.VeterinarioDto;

@Service
public class VeterinarioService {

    private static final String RUTA = "/api/clinica/veterinarios";

    private final RestClient restClient;

    public VeterinarioService(RestClient gatewayRestClient) {
        this.restClient = gatewayRestClient;
    }

    public List<VeterinarioDto> listar() {
        return restClient.get().uri(RUTA)
                .retrieve()
                .body(new ParameterizedTypeReference<List<VeterinarioDto>>() { });
    }

    public VeterinarioDto obtener(Long id) {
        return restClient.get().uri(RUTA + "/{id}", id).retrieve().body(VeterinarioDto.class);
    }

    public VeterinarioDto guardar(VeterinarioDto veterinario) {
        if (veterinario.getId() == null) {
            return restClient.post().uri(RUTA).body(veterinario).retrieve().body(VeterinarioDto.class);
        }
        return restClient.put().uri(RUTA + "/{id}", veterinario.getId()).body(veterinario)
                .retrieve().body(VeterinarioDto.class);
    }

    public void eliminar(Long id) {
        restClient.delete().uri(RUTA + "/{id}", id).retrieve().toBodilessEntity();
    }
}
