package com.veterinaria.frontend.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import com.veterinaria.frontend.dto.ResumenDto;

@Service
public class ResumenService {

    private final RestClient restClient;

    public ResumenService(RestClient gatewayRestClient) {
        this.restClient = gatewayRestClient;
    }

    public ResumenDto obtener() {
        return restClient.get().uri("/api/clinica/resumen").retrieve().body(ResumenDto.class);
    }
}
