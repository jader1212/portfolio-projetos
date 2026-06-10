package br.com.portfolio.controller;

import br.com.portfolio.dto.RelatorioPortfolioResponse;
import br.com.portfolio.service.RelatorioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/relatorios")
@Tag(name = "Relatórios", description = "Relatórios resumidos do portfólio")
public class RelatorioController {

    private final RelatorioService relatorioService;

    public RelatorioController(RelatorioService relatorioService) {
        this.relatorioService = relatorioService;
    }

    @GetMapping("/portfolio")
    @Operation(summary = "Gera relatório resumido do portfólio")
    public RelatorioPortfolioResponse gerarResumoPortfolio() {
        return relatorioService.gerarResumoPortfolio();
    }
}
