package br.com.portfolio.dto;

import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ProjetoAtualizarRequest(
        String nome,
        LocalDate dataInicio,
        LocalDate previsaoTermino,
        LocalDate dataRealTermino,

        @PositiveOrZero(message = "O orçamento total não pode ser negativo.")
        BigDecimal orcamentoTotal,

        String descricao,
        Long gerenteId
) {
}
