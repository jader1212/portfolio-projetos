package br.com.portfolio.dto;

import br.com.portfolio.enums.StatusProjeto;

import java.math.BigDecimal;

public record ResumoStatusResponse(
        StatusProjeto status,
        String statusDescricao,
        long quantidadeProjetos,
        BigDecimal totalOrcado
) {
}
