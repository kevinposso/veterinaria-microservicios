package com.veterinaria.frontend.service;

import java.util.List;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import com.veterinaria.frontend.dto.HistoriaClinicaDto;

@Service
public class HistoriaClinicaService {

    private static final String RUTA = "/api/clinica/historias";
    private static final ParameterizedTypeReference<List<HistoriaClinicaDto>> LISTA =
            new ParameterizedTypeReference<>() { };

    private final RestClient restClient;

    public HistoriaClinicaService(RestClient gatewayRestClient) {
        this.restClient = gatewayRestClient;
    }

    public List<HistoriaClinicaDto> listar() {
        return restClient.get().uri(RUTA).retrieve().body(LISTA);
    }

    public List<HistoriaClinicaDto> listarPorMascota(Long mascotaId) {
        return restClient.get().uri(RUTA + "/mascota/{id}", mascotaId).retrieve().body(LISTA);
    }

    public HistoriaClinicaDto crear(HistoriaClinicaDto historia) {
        return restClient.post().uri(RUTA).body(historia).retrieve().body(HistoriaClinicaDto.class);
    }
}
