package br.com.portfolio.service;

import br.com.portfolio.dto.MembroCriarRequest;
import br.com.portfolio.dto.MembroResponse;
import br.com.portfolio.entity.Membro;
import br.com.portfolio.exception.RecursoNaoEncontradoException;
import br.com.portfolio.mapper.MembroMapper;
import br.com.portfolio.repository.MembroRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class MembroService {

    private final MembroRepository membroRepository;
    private final MembroMapper membroMapper;

    public MembroService(MembroRepository membroRepository, MembroMapper membroMapper) {
        this.membroRepository = membroRepository;
        this.membroMapper = membroMapper;
    }

    @Transactional
    public MembroResponse criar(MembroCriarRequest request) {
        Membro membro = new Membro();
        membro.setNome(request.nome().trim());
        membro.setAtribuicao(request.atribuicao().trim().toLowerCase(Locale.forLanguageTag("pt-BR")));
        return membroMapper.toResponse(membroRepository.save(membro));
    }

    @Transactional(readOnly = true)
    public List<MembroResponse> listar() {
        return membroRepository.findAll()
                .stream()
                .map(membroMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public MembroResponse buscarPorId(Long id) {
        return membroMapper.toResponse(buscarEntidadePorId(id));
    }

    public Membro buscarEntidadePorId(Long id) {
        return membroRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Membro não encontrado."));
    }
}
