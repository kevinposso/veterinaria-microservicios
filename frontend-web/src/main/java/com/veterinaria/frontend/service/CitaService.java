package com.veterinaria.frontend.service;

import java.util.List;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import com.veterinaria.frontend.dto.CitaDto;

@Service
public class CitaService {

    private static final String RUTA = "/api/clinica/citas";
    private static final ParameterizedTypeReference<List<CitaDto>> LISTA = new ParameterizedTypeReference<>() { };

    private final RestClient restClient;

    public CitaService(RestClient gatewayRestClient) {
        this.restClient = gatewayRestClient;
    }

    public List<CitaDto> listar() {
        return restClient.get().uri(RUTA).retrieve().body(LISTA);
    }

    public List<CitaDto> listarPorVeterinario(Long veterinarioId) {
        return restClient.get().uri(RUTA + "/veterinario/{id}", veterinarioId).retrieve().body(LISTA);
    }

    public CitaDto obtener(Long id) {
        return restClient.get().uri(RUTA + "/{id}", id).retrieve().body(CitaDto.class);
    }

    public CitaDto guardar(CitaDto cita) {
        if (cita.getId() == null) {
            return restClient.post().uri(RUTA).body(cita).retrieve().body(CitaDto.class);
        }
        return restClient.put().uri(RUTA + "/{id}", cita.getId()).body(cita).retrieve().body(CitaDto.class);
    }

    public void eliminar(Long id) {
        restClient.delete().uri(RUTA + "/{id}", id).retrieve().toBodilessEntity();
    }
}
