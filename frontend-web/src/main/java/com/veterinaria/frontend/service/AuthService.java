package com.veterinaria.frontend.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import com.veterinaria.frontend.dto.LoginDto;
import com.veterinaria.frontend.dto.UsuarioSesion;

@Service
public class AuthService {

    private final RestClient restClient;

    public AuthService(RestClient gatewayRestClient) {
        this.restClient = gatewayRestClient;
    }

    public UsuarioSesion login(LoginDto login) {
        return restClient.post().uri("/api/usuarios/login").body(login).retrieve().body(UsuarioSesion.class);
    }
}
