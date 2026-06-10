package br.com.portfolio.service;

import br.com.portfolio.dto.ProjetoAtualizarRequest;
import br.com.portfolio.dto.ProjetoCriarRequest;
import br.com.portfolio.dto.ProjetoResponse;
import br.com.portfolio.dto.ProjetoStatusRequest;
import br.com.portfolio.entity.Membro;
import br.com.portfolio.entity.Projeto;
import br.com.portfolio.enums.StatusProjeto;
import br.com.portfolio.exception.NegocioException;
import br.com.portfolio.exception.RecursoNaoEncontradoException;
import br.com.portfolio.mapper.ProjetoMapper;
import br.com.portfolio.repository.MembroRepository;
import br.com.portfolio.repository.ProjetoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.time.LocalDate;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
public class ProjetoService {

    private static final int MINIMO_MEMBROS = 1;
    private static final int MAXIMO_MEMBROS = 10;
    private static final int MAXIMO_PROJETOS_ATIVOS_POR_MEMBRO = 3;

    private final ProjetoRepository projetoRepository;
    private final MembroRepository membroRepository;
    private final ProjetoMapper projetoMapper;

    public ProjetoService(
            ProjetoRepository projetoRepository,
            MembroRepository membroRepository,
            ProjetoMapper projetoMapper
    ) {
        this.projetoRepository = projetoRepository;
        this.membroRepository = membroRepository;
        this.projetoMapper = projetoMapper;
    }

    @Transactional
    public ProjetoResponse criar(ProjetoCriarRequest request) {
        validarDatas(request.dataInicio(), request.previsaoTermino(), request.dataRealTermino());
        Membro gerente = buscarMembro(request.gerenteId());
        Set<Membro> membros = buscarMembros(request.membrosIds());
        validarQuantidadeMembros(membros.size());
        validarSomenteFuncionarios(membros);
        validarLimiteProjetosAtivos(membros, null);
        Projeto projeto = new Projeto();
        projeto.setNome(request.nome().trim());
        projeto.setDataInicio(request.dataInicio());
        projeto.setPrevisaoTermino(request.previsaoTermino());
        projeto.setDataRealTermino(request.dataRealTermino());
        projeto.setOrcamentoTotal(request.orcamentoTotal());
        projeto.setDescricao(request.descricao());
        projeto.setGerenteResponsavel(gerente);
        projeto.setStatus(StatusProjeto.EM_ANALISE);
        projeto.setMembros(membros);
        return projetoMapper.toResponse(projetoRepository.save(projeto));
    }

    @Transactional(readOnly = true)
    public Page<ProjetoResponse> listar(String nome, StatusProjeto status, Pageable pageable) {
        String nomeFiltro = nome == null || nome.isBlank() ? null : nome.trim();
        return projetoRepository.listarComFiltros(nomeFiltro, status, pageable).map(projetoMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public ProjetoResponse buscarPorId(Long id) {
        return projetoMapper.toResponse(buscarEntidadePorId(id));
    }

    @Transactional
    public ProjetoResponse atualizar(Long id, ProjetoAtualizarRequest request) {
        Projeto projeto = buscarEntidadePorId(id);
        if (request.nome() != null && !request.nome().isBlank()) {
            projeto.setNome(request.nome().trim());
        }
        if (request.dataInicio() != null) {
            projeto.setDataInicio(request.dataInicio());
        }
        if (request.previsaoTermino() != null) {
            projeto.setPrevisaoTermino(request.previsaoTermino());
        }
        if (request.dataRealTermino() != null) {
            projeto.setDataRealTermino(request.dataRealTermino());
        }
        if (request.orcamentoTotal() != null) {
            projeto.setOrcamentoTotal(request.orcamentoTotal());
        }
        if (request.descricao() != null) {
            projeto.setDescricao(request.descricao());
        }
        if (request.gerenteId() != null) {
            projeto.setGerenteResponsavel(buscarMembro(request.gerenteId()));
        }
        validarDatas(projeto.getDataInicio(), projeto.getPrevisaoTermino(), projeto.getDataRealTermino());
        return projetoMapper.toResponse(projetoRepository.save(projeto));
    }

    @Transactional
    public ProjetoResponse alterarStatus(Long id, ProjetoStatusRequest request) {
        Projeto projeto = buscarEntidadePorId(id);
        StatusProjeto novoStatus = request.novoStatus();
        StatusProjeto statusAtual = projeto.getStatus();
        if (novoStatus == statusAtual) {
            return projetoMapper.toResponse(projeto);
        }
        if (statusAtual.finalizado()) {
            throw new NegocioException("Projeto finalizado não pode mudar de status.");
        }
        if (novoStatus != StatusProjeto.CANCELADO && statusAtual.proximo() != novoStatus) {
            throw new NegocioException("A transição de status deve seguir a sequência definida.");
        }
        projeto.setStatus(novoStatus);
        if (novoStatus == StatusProjeto.ENCERRADO && projeto.getDataRealTermino() == null) {
            projeto.setDataRealTermino(LocalDate.now());
        }
        return projetoMapper.toResponse(projetoRepository.save(projeto));
    }

    @Transactional
    public void excluir(Long id) {
        Projeto projeto = buscarEntidadePorId(id);
        if (projeto.getStatus().impedeExclusao()) {
            throw new NegocioException("Projeto com status iniciado, em andamento ou encerrado não pode ser excluído.");
        }
        projetoRepository.delete(projeto);
    }

    @Transactional
    public ProjetoResponse adicionarMembro(Long projetoId, Long membroId) {
        Projeto projeto = buscarEntidadePorId(projetoId);
        validarProjetoPermiteAlterarEquipe(projeto);
        if (projeto.getMembros().stream().anyMatch(membro -> membro.getId().equals(membroId))) {
            return projetoMapper.toResponse(projeto);
        }
        if (projeto.getMembros().size() >= MAXIMO_MEMBROS) {
            throw new NegocioException("O projeto não pode ter mais de 10 membros.");
        }
        Membro membro = buscarMembro(membroId);
        validarSomenteFuncionarios(List.of(membro));
        validarLimiteProjetosAtivos(List.of(membro), projeto.getId());
        projeto.getMembros().add(membro);
        return projetoMapper.toResponse(projetoRepository.save(projeto));
    }

    @Transactional
    public ProjetoResponse removerMembro(Long projetoId, Long membroId) {
        Projeto projeto = buscarEntidadePorId(projetoId);
        validarProjetoPermiteAlterarEquipe(projeto);
        boolean membroEstaNoProjeto = projeto.getMembros().stream().anyMatch(membro -> membro.getId().equals(membroId));
        if (!membroEstaNoProjeto) {
            return projetoMapper.toResponse(projeto);
        }
        if (projeto.getMembros().size() <= MINIMO_MEMBROS) {
            throw new NegocioException("O projeto deve manter pelo menos 1 membro.");
        }
        projeto.getMembros().removeIf(membro -> membro.getId().equals(membroId));
        return projetoMapper.toResponse(projetoRepository.save(projeto));
    }

    private Projeto buscarEntidadePorId(Long id) {
        return projetoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Projeto não encontrado."));
    }

    private Membro buscarMembro(Long id) {
        return membroRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Membro não encontrado."));
    }

    private Set<Membro> buscarMembros(Set<Long> membrosIds) {
        List<Membro> membros = membroRepository.findAllById(membrosIds);
        if (membros.size() != membrosIds.size()) {
            throw new RecursoNaoEncontradoException("Um ou mais membros não foram encontrados.");
        }
        return new LinkedHashSet<>(membros);
    }

    private void validarDatas(LocalDate dataInicio, LocalDate previsaoTermino, LocalDate dataRealTermino) {
        if (dataInicio == null || previsaoTermino == null) {
            throw new NegocioException("Data de início e previsão de término são obrigatórias.");
        }
        if (previsaoTermino.isBefore(dataInicio)) {
            throw new NegocioException("A previsão de término não pode ser anterior à data de início.");
        }
        if (dataRealTermino != null && dataRealTermino.isBefore(dataInicio)) {
            throw new NegocioException("A data real de término não pode ser anterior à data de início.");
        }
    }

    private void validarQuantidadeMembros(int quantidade) {
        if (quantidade < MINIMO_MEMBROS || quantidade > MAXIMO_MEMBROS) {
            throw new NegocioException("O projeto deve ter de 1 a 10 membros.");
        }
    }

    private void validarSomenteFuncionarios(Collection<Membro> membros) {
        boolean possuiNaoFuncionario = membros.stream()
                .anyMatch(membro -> !normalizar(membro.getAtribuicao()).equals("funcionario"));
        if (possuiNaoFuncionario) {
            throw new NegocioException("Apenas membros com atribuição funcionário podem ser associados ao projeto.");
        }
    }

    private void validarLimiteProjetosAtivos(Collection<Membro> membros, Long projetoAtualId) {
        for (Membro membro : membros) {
            long totalAtivos = projetoRepository.contarProjetosAtivosDoMembro(
                    membro.getId(),
                    StatusProjeto.ENCERRADO,
                    StatusProjeto.CANCELADO,
                    projetoAtualId
            );
            if (totalAtivos >= MAXIMO_PROJETOS_ATIVOS_POR_MEMBRO) {
                throw new NegocioException("O membro " + membro.getNome() + " já está alocado em 3 projetos ativos.");
            }
        }
    }

    private void validarProjetoPermiteAlterarEquipe(Projeto projeto) {
        if (projeto.getStatus().finalizado()) {
            throw new NegocioException("Não é possível alterar a equipe de um projeto encerrado ou cancelado.");
        }
    }

    private String normalizar(String texto) {
        if (texto == null) {
            return "";
        }
        String semAcentos = Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return semAcentos.toLowerCase(Locale.ROOT).trim();
    }
}
