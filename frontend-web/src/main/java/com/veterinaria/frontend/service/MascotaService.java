package com.veterinaria.frontend.service;

import java.util.List;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import com.veterinaria.frontend.dto.MascotaDto;

@Service
public class MascotaService {

    private static final String RUTA = "/api/clinica/mascotas";

    private final RestClient restClient;

    public MascotaService(RestClient gatewayRestClient) {
        this.restClient = gatewayRestClient;
    }

    public List<MascotaDto> listar() {
        return restClient.get().uri(RUTA)
                .retrieve()
                .body(new ParameterizedTypeReference<List<MascotaDto>>() { });
    }

    public MascotaDto obtener(Long id) {
        return restClient.get().uri(RUTA + "/{id}", id).retrieve().body(MascotaDto.class);
    }

    public MascotaDto guardar(MascotaDto mascota) {
        if (mascota.getId() == null) {
            return restClient.post().uri(RUTA).body(mascota).retrieve().body(MascotaDto.class);
        }
        return restClient.put().uri(RUTA + "/{id}", mascota.getId()).body(mascota).retrieve().body(MascotaDto.class);
    }

    public void eliminar(Long id) {
        restClient.delete().uri(RUTA + "/{id}", id).retrieve().toBodilessEntity();
    }
}
