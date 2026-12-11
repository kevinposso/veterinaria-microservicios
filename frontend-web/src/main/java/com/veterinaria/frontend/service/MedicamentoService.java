package com.veterinaria.frontend.service;

import java.util.List;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import com.veterinaria.frontend.dto.MedicamentoDto;

@Service
public class MedicamentoService {

    private static final String RUTA = "/api/inventario/medicamentos";
    private static final ParameterizedTypeReference<List<MedicamentoDto>> LISTA =
            new ParameterizedTypeReference<>() { };

    private final RestClient restClient;

    public MedicamentoService(RestClient gatewayRestClient) {
        this.restClient = gatewayRestClient;
    }

    public List<MedicamentoDto> listar() {
        return restClient.get().uri(RUTA).retrieve().body(LISTA);
    }

    public MedicamentoDto crear(MedicamentoDto medicamento) {
        return restClient.post().uri(RUTA).body(medicamento).retrieve().body(MedicamentoDto.class);
    }

    public void eliminar(Long id) {
        restClient.delete().uri(RUTA + "/{id}", id).retrieve().toBodilessEntity();
    }
}
