package br.com.portfolio.service;

import br.com.portfolio.enums.RiscoProjeto;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CalculadoraRiscoTest {

    private final CalculadoraRisco calculadoraRisco = new CalculadoraRisco();

    @Test
    void deveCalcularBaixoRisco() {
        RiscoProjeto risco = calculadoraRisco.calcular(
                new BigDecimal("100000"),
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 3, 31)
        );
        assertEquals(RiscoProjeto.BAIXO, risco);
    }

    @Test
    void deveCalcularMedioRiscoPorOrcamento() {
        RiscoProjeto risco = calculadoraRisco.calcular(
                new BigDecimal("200000"),
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 2, 1)
        );
        assertEquals(RiscoProjeto.MEDIO, risco);
    }

    @Test
    void deveCalcularAltoRiscoPorPrazo() {
        RiscoProjeto risco = calculadoraRisco.calcular(
                new BigDecimal("50000"),
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 8, 1)
        );
        assertEquals(RiscoProjeto.ALTO, risco);
    }
}
