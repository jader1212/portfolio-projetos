package br.com.portfolio.service;

import br.com.portfolio.dto.RelatorioPortfolioResponse;
import br.com.portfolio.dto.ResumoStatusResponse;
import br.com.portfolio.entity.Projeto;
import br.com.portfolio.enums.StatusProjeto;
import br.com.portfolio.repository.ProjetoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

@Service
public class RelatorioService {

    private final ProjetoRepository projetoRepository;

    public RelatorioService(ProjetoRepository projetoRepository) {
        this.projetoRepository = projetoRepository;
    }

    @Transactional(readOnly = true)
    public RelatorioPortfolioResponse gerarResumoPortfolio() {
        List<Projeto> projetos = projetoRepository.findAll();
        List<ResumoStatusResponse> resumoPorStatus = Arrays.stream(StatusProjeto.values())
                .map(status -> gerarResumoStatus(status, projetos))
                .toList();
        BigDecimal totalGeral = projetos.stream()
                .map(Projeto::getOrcamentoTotal)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        double mediaDuracaoEncerrados = projetos.stream()
                .filter(projeto -> projeto.getStatus() == StatusProjeto.ENCERRADO)
                .filter(projeto -> projeto.getDataInicio() != null && projeto.getDataRealTermino() != null)
                .mapToLong(projeto -> ChronoUnit.DAYS.between(projeto.getDataInicio(), projeto.getDataRealTermino()))
                .average()
                .orElse(0);
        long totalMembrosUnicos = projetos.stream()
                .flatMap(projeto -> projeto.getMembros().stream())
                .map(membro -> membro.getId())
                .filter(Objects::nonNull)
                .distinct()
                .count();
        return new RelatorioPortfolioResponse(
                resumoPorStatus,
                totalGeral,
                mediaDuracaoEncerrados,
                totalMembrosUnicos
        );
    }

    private ResumoStatusResponse gerarResumoStatus(StatusProjeto status, List<Projeto> projetos) {
        List<Projeto> projetosDoStatus = projetos.stream()
                .filter(projeto -> projeto.getStatus() == status)
                .toList();
        BigDecimal totalOrcado = projetosDoStatus.stream()
                .map(Projeto::getOrcamentoTotal)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new ResumoStatusResponse(
                status,
                status.getDescricao(),
                projetosDoStatus.size(),
                totalOrcado
        );
    }
}
