package br.com.portfolio.mapper;

import br.com.portfolio.dto.MembroResponse;
import br.com.portfolio.entity.Membro;
import org.springframework.stereotype.Component;

@Component
public class MembroMapper {

    public MembroResponse toResponse(Membro membro) {
        return new MembroResponse(
                membro.getId(),
                membro.getNome(),
                membro.getAtribuicao()
        );
    }
}
