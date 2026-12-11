package com.veterinaria.clinica.client;

import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import com.veterinaria.clinica.dto.DescontarStockRequest;
import com.veterinaria.clinica.dto.MedicamentoRemoto;
import com.veterinaria.clinica.exception.ServicioNoDisponibleException;

@Component
public class InventarioClientFallbackFactory implements FallbackFactory<InventarioClient> {

    @Override
    public InventarioClient create(Throwable cause) {
        return new InventarioClient() {

            @Override
            public MedicamentoRemoto obtenerMedicamento(Long id) {
                throw error();
            }

            @Override
            public MedicamentoRemoto descontarStock(Long id, DescontarStockRequest request) {
                throw error();
            }

            private RuntimeException error() {
                if (cause instanceof RuntimeException runtime) {
                    return runtime;
                }
                return new ServicioNoDisponibleException(
                        "El servicio de inventario no está disponible en este momento", cause);
            }
        };
    }
}
