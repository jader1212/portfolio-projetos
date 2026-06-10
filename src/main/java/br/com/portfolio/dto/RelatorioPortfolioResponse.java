package br.com.portfolio.dto;

import java.math.BigDecimal;
import java.util.List;

public record RelatorioPortfolioResponse(
        List<ResumoStatusResponse> resumoPorStatus,
        BigDecimal totalGeralOrcado,
        double mediaDuracaoProjetosEncerradosEmDias,
        long totalMembrosUnicosAlocados
) {
}
