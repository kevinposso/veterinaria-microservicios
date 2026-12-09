package com.veterinaria.frontend.config;

import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.veterinaria.frontend.dto.ErrorApi;
import com.veterinaria.frontend.exception.ApiException;

/**
 * El frontend nunca llama directamente a los microservicios: todas las peticiones
 * salen hacia el API Gateway, cuya URL llega por la variable de entorno GATEWAY_URL.
 */
@Configuration
public class RestClientConfig {

    @Bean
    public RestClient gatewayRestClient(RestClient.Builder builder, ObjectMapper objectMapper,
            @Value("${app.gateway-url}") String gatewayUrl) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(3));
        requestFactory.setReadTimeout(Duration.ofSeconds(10));

        return builder
                .baseUrl(gatewayUrl)
                .requestFactory(requestFactory)
                .defaultStatusHandler(HttpStatusCode::isError, (request, response) -> {
                    ErrorApi error = null;
                    try {
                        error = objectMapper.readValue(response.getBody(), ErrorApi.class);
                    } catch (Exception ignorada) {
                        // Cuerpo vacio o con otro formato (por ejemplo, un 503 del gateway)
                    }
                    throw new ApiException(response.getStatusCode().value(), error);
                })
                .build();
    }
}
