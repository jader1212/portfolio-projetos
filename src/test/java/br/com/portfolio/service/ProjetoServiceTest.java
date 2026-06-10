package br.com.portfolio.service;

import br.com.portfolio.dto.ProjetoStatusRequest;
import br.com.portfolio.entity.Membro;
import br.com.portfolio.entity.Projeto;
import br.com.portfolio.enums.StatusProjeto;
import br.com.portfolio.exception.NegocioException;
import br.com.portfolio.mapper.ProjetoMapper;
import br.com.portfolio.repository.MembroRepository;
import br.com.portfolio.repository.ProjetoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.LinkedHashSet;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProjetoServiceTest {

    @Mock
    private ProjetoRepository projetoRepository;

    @Mock
    private MembroRepository membroRepository;

    @Mock
    private ProjetoMapper projetoMapper;

    @InjectMocks
    private ProjetoService projetoService;

    @Test
    void naoDeveExcluirProjetoIniciado() {
        Projeto projeto = projetoComStatus(StatusProjeto.INICIADO);
        when(projetoRepository.findById(1L)).thenReturn(Optional.of(projeto));
        assertThrows(NegocioException.class, () -> projetoService.excluir(1L));
    }

    @Test
    void naoDevePularStatus() {
        Projeto projeto = projetoComStatus(StatusProjeto.EM_ANALISE);
        when(projetoRepository.findById(1L)).thenReturn(Optional.of(projeto));
        ProjetoStatusRequest request = new ProjetoStatusRequest(StatusProjeto.ANALISE_APROVADA);
        assertThrows(NegocioException.class, () -> projetoService.alterarStatus(1L, request));
    }

    @Test
    void devePermitirCancelamentoAQualquerMomento() {
        Projeto projeto = projetoComStatus(StatusProjeto.PLANEJADO);
        when(projetoRepository.findById(1L)).thenReturn(Optional.of(projeto));
        when(projetoRepository.save(any(Projeto.class))).thenAnswer(invocation -> invocation.getArgument(0));
        projetoService.alterarStatus(1L, new ProjetoStatusRequest(StatusProjeto.CANCELADO));
        assertEquals(StatusProjeto.CANCELADO, projeto.getStatus());
        verify(projetoRepository).save(projeto);
    }

    @Test
    void naoDeveAdicionarMembroQueNaoSejaFuncionario() {
        Projeto projeto = projetoComStatus(StatusProjeto.EM_ANALISE);
        projeto.setMembros(new LinkedHashSet<>());
        Membro membro = new Membro();
        membro.setId(2L);
        membro.setNome("João");
        membro.setAtribuicao("terceirizado");
        when(projetoRepository.findById(1L)).thenReturn(Optional.of(projeto));
        when(membroRepository.findById(2L)).thenReturn(Optional.of(membro));
        assertThrows(NegocioException.class, () -> projetoService.adicionarMembro(1L, 2L));
    }

    private Projeto projetoComStatus(StatusProjeto status) {
        Projeto projeto = new Projeto();
        projeto.setId(1L);
        projeto.setStatus(status);
        return projeto;
    }
}
