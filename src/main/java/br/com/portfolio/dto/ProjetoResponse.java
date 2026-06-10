package br.com.portfolio.dto;

import br.com.portfolio.enums.RiscoProjeto;
import br.com.portfolio.enums.StatusProjeto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

public record ProjetoResponse(
        Long id,
        String nome,
        LocalDate dataInicio,
        LocalDate previsaoTermino,
        LocalDate dataRealTermino,
        BigDecimal orcamentoTotal,
        String descricao,
        MembroResponse gerenteResponsavel,
        StatusProjeto status,
        String statusDescricao,
        RiscoProjeto risco,
        String riscoDescricao,
        Set<MembroResponse> membros
) {
}
