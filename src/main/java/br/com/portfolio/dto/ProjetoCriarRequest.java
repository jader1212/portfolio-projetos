package br.com.portfolio.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

public record ProjetoCriarRequest(
        @Schema(example = "Sistema de Vendas")
        @NotBlank(message = "O nome do projeto é obrigatório.")
        String nome,

        @NotNull(message = "A data de início é obrigatória.")
        LocalDate dataInicio,

        @NotNull(message = "A previsão de término é obrigatória.")
        LocalDate previsaoTermino,

        LocalDate dataRealTermino,

        @NotNull(message = "O orçamento total é obrigatório.")
        @PositiveOrZero(message = "O orçamento total não pode ser negativo.")
        BigDecimal orcamentoTotal,

        String descricao,

        @NotNull(message = "O gerente responsável é obrigatório.")
        Long gerenteId,

        @NotEmpty(message = "Informe pelo menos um membro para o projeto.")
        @Size(min = 1, max = 10, message = "O projeto deve ter de 1 a 10 membros.")
        Set<Long> membrosIds
) {
}
