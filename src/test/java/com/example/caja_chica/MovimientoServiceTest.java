package com.example.caja_chica.service;

import com.example.caja_chica.model.CajaChica;
import com.example.caja_chica.model.Movimiento;
import com.example.caja_chica.repository.CajaChicaRepository;
import com.example.caja_chica.repository.MovimientoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
public class MovimientoServiceTest {

    @Mock
    private MovimientoRepository movimientoRepository;

    @Mock
    private CajaChicaRepository cajaChicaRepository;

    @InjectMocks
    private MovimientoService movimientoService;

    @Test
    void noDebePermitirEgresoSinSaldo() {

        CajaChica caja = new CajaChica();
        caja.setId(1L);
        caja.setSaldoActual(new BigDecimal("100"));

        // simulamos que la caja existe
        org.mockito.Mockito.when(cajaChicaRepository.findById(1L))
                .thenReturn(Optional.of(caja));

        // aquí esperamos que falle
        RuntimeException error = assertThrows(RuntimeException.class, () -> {
            movimientoService.registrarMovimiento(
                    1L,
                    "EGRESO",
                    new BigDecimal("200"),
                    "prueba"
            );
        });

        assertEquals("Saldo insuficiente", error.getMessage());
    }

    @Test
    void debeRegistrarIngresoCorrectamente() {
        CajaChica caja = new CajaChica();
        caja.setId(1L);
        caja.setSaldoActual(new BigDecimal("100"));

        Mockito.when(cajaChicaRepository.findById(1L))
                .thenReturn(Optional.of(caja));

        Mockito.when(cajaChicaRepository.save(Mockito.any(CajaChica.class)))
                .thenReturn(caja);

        Mockito.when(movimientoRepository.save(Mockito.any(Movimiento.class)))
                .thenAnswer(i -> i.getArgument(0));

        Movimiento movimiento = movimientoService.registrarMovimiento(
                1L,
                "INGRESO",
                new BigDecimal("50"),
                "Ingreso de prueba"
        );

        assertNotNull(movimiento);
        assertEquals("INGRESO", movimiento.getTipo());
        assertEquals(new BigDecimal("150"), caja.getSaldoActual());
    }

    @Test
    void debeRegistrarEgresoCorrectamente() {
        CajaChica caja = new CajaChica();
        caja.setId(1L);
        caja.setSaldoActual(new BigDecimal("200"));

        Mockito.when(cajaChicaRepository.findById(1L))
                .thenReturn(Optional.of(caja));

        Mockito.when(cajaChicaRepository.save(Mockito.any(CajaChica.class)))
                .thenReturn(caja);

        Mockito.when(movimientoRepository.save(Mockito.any(Movimiento.class)))
                .thenAnswer(i -> i.getArgument(0));

        Movimiento movimiento = movimientoService.registrarMovimiento(
                1L,
                "EGRESO",
                new BigDecimal("80"),
                "Egreso de prueba"
        );

        assertNotNull(movimiento);
        assertEquals("EGRESO", movimiento.getTipo());
        assertEquals(new BigDecimal("120"), caja.getSaldoActual());
    }
}
