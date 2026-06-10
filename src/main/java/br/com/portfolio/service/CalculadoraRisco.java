package br.com.portfolio.service;

import br.com.portfolio.enums.RiscoProjeto;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Component
public class CalculadoraRisco {

    private static final BigDecimal LIMITE_BAIXO = new BigDecimal("100000");
    private static final BigDecimal LIMITE_MEDIO = new BigDecimal("500000");

    public RiscoProjeto calcular(BigDecimal orcamento, LocalDate dataInicio, LocalDate previsaoTermino) {
        long meses = calcularMesesArredondados(dataInicio, previsaoTermino);
        BigDecimal valor = orcamento == null ? BigDecimal.ZERO : orcamento;
        if (valor.compareTo(LIMITE_MEDIO) > 0 || meses > 6) {
            return RiscoProjeto.ALTO;
        }
        boolean orcamentoMedio = valor.compareTo(LIMITE_BAIXO) > 0 && valor.compareTo(LIMITE_MEDIO) <= 0;
        boolean prazoMedio = meses > 3 && meses <= 6;
        if (orcamentoMedio || prazoMedio) {
            return RiscoProjeto.MEDIO;
        }
        return RiscoProjeto.BAIXO;
    }

    private long calcularMesesArredondados(LocalDate dataInicio, LocalDate previsaoTermino) {
        if (dataInicio == null || previsaoTermino == null || previsaoTermino.isBefore(dataInicio)) {
            return 0;
        }
        long dias = ChronoUnit.DAYS.between(dataInicio, previsaoTermino);
        return (dias + 29) / 30;
    }
}
