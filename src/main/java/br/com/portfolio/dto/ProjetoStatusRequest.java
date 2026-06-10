package br.com.portfolio.dto;

import br.com.portfolio.enums.StatusProjeto;
import jakarta.validation.constraints.NotNull;

public record ProjetoStatusRequest(
        @NotNull(message = "O novo status é obrigatório.")
        StatusProjeto novoStatus
) {
}
