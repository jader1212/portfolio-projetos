package br.com.portfolio.repository;

import br.com.portfolio.entity.Projeto;
import br.com.portfolio.enums.StatusProjeto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProjetoRepository extends JpaRepository<Projeto, Long> {

    @Query("""
            select p
            from Projeto p
            where (:nome is null or lower(p.nome) like lower(concat(concat('%', :nome), '%')))
              and (:status is null or p.status = :status)
            """)
    Page<Projeto> listarComFiltros(
            @Param("nome") String nome,
            @Param("status") StatusProjeto status,
            Pageable pageable
    );

    @Query("""
            select count(p)
            from Projeto p
            join p.membros m
            where m.id = :membroId
              and p.status <> :encerrado
              and p.status <> :cancelado
              and (:projetoAtualId is null or p.id <> :projetoAtualId)
            """)
    long contarProjetosAtivosDoMembro(
            @Param("membroId") Long membroId,
            @Param("encerrado") StatusProjeto encerrado,
            @Param("cancelado") StatusProjeto cancelado,
            @Param("projetoAtualId") Long projetoAtualId
    );
}
