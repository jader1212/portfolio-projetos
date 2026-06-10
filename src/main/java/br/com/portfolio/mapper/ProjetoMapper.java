package br.com.portfolio.mapper;

import br.com.portfolio.dto.MembroResponse;
import br.com.portfolio.dto.ProjetoResponse;
import br.com.portfolio.entity.Projeto;
import br.com.portfolio.enums.RiscoProjeto;
import br.com.portfolio.service.CalculadoraRisco;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class ProjetoMapper {

    private final MembroMapper membroMapper;
    private final CalculadoraRisco calculadoraRisco;

    public ProjetoMapper(MembroMapper membroMapper, CalculadoraRisco calculadoraRisco) {
        this.membroMapper = membroMapper;
        this.calculadoraRisco = calculadoraRisco;
    }

    public ProjetoResponse toResponse(Projeto projeto) {
        RiscoProjeto risco = calculadoraRisco.calcular(
                projeto.getOrcamentoTotal(),
                projeto.getDataInicio(),
                projeto.getPrevisaoTermino()
        );
        Set<MembroResponse> membros = projeto.getMembros()
                .stream()
                .sorted(Comparator.comparing(membro -> membro.getId() == null ? 0L : membro.getId()))
                .map(membroMapper::toResponse)
                .collect(Collectors.toCollection(LinkedHashSet::new));
        return new ProjetoResponse(
                projeto.getId(),
                projeto.getNome(),
                projeto.getDataInicio(),
                projeto.getPrevisaoTermino(),
                projeto.getDataRealTermino(),
                projeto.getOrcamentoTotal(),
                projeto.getDescricao(),
                membroMapper.toResponse(projeto.getGerenteResponsavel()),
                projeto.getStatus(),
                projeto.getStatus().getDescricao(),
                risco,
                risco.getDescricao(),
                membros
        );
    }
}
