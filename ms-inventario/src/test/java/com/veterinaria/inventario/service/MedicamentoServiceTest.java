package com.veterinaria.inventario.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.veterinaria.inventario.entity.Medicamento;
import com.veterinaria.inventario.exception.ConflictoException;
import com.veterinaria.inventario.mapper.MedicamentoMapper;
import com.veterinaria.inventario.repository.MedicamentoRepository;

@ExtendWith(MockitoExtension.class)
class MedicamentoServiceTest {

    @Mock
    private MedicamentoRepository repository;

    private MedicamentoService service;

    @BeforeEach
    void setUp() {
        service = new MedicamentoService(repository, new MedicamentoMapper());
    }

    @Test
    void descontarStockUsaLaLecturaConBloqueoDeFila() {
        Medicamento medicamento = medicamento(1L, 5);
        when(repository.findByIdForUpdate(1L)).thenReturn(Optional.of(medicamento));

        var actualizado = service.descontarStock(1L, 3);

        assertThat(actualizado.stock()).isEqualTo(2);
        verify(repository).findByIdForUpdate(1L);
        verify(repository, never()).findById(1L);
    }

    @Test
    void stockInsuficienteNoCambiaLaExistencia() {
        Medicamento medicamento = medicamento(1L, 1);
        when(repository.findByIdForUpdate(1L)).thenReturn(Optional.of(medicamento));

        assertThatThrownBy(() -> service.descontarStock(1L, 2))
                .isInstanceOf(ConflictoException.class);

        assertThat(medicamento.getStock()).isEqualTo(1);
        verify(repository).findByIdForUpdate(1L);
    }

    private Medicamento medicamento(Long id, int stock) {
        Medicamento medicamento = new Medicamento();
        medicamento.setId(id);
        medicamento.setNombre("Medicamento de prueba");
        medicamento.setPresentacion("Caja");
        medicamento.setStock(stock);
        medicamento.setPrecio(BigDecimal.ONE);
        return medicamento;
    }
}
