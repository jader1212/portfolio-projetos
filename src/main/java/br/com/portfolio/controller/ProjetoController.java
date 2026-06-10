package br.com.portfolio.controller;

import br.com.portfolio.dto.ProjetoAtualizarRequest;
import br.com.portfolio.dto.ProjetoCriarRequest;
import br.com.portfolio.dto.ProjetoResponse;
import br.com.portfolio.dto.ProjetoStatusRequest;
import br.com.portfolio.enums.StatusProjeto;
import br.com.portfolio.service.ProjetoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/projetos")
@Tag(name = "Projetos", description = "Gerenciamento do portfólio de projetos")
public class ProjetoController {

    private final ProjetoService projetoService;

    public ProjetoController(ProjetoService projetoService) {
        this.projetoService = projetoService;
    }

    @PostMapping
    @Operation(summary = "Cria um projeto")
    public ResponseEntity<ProjetoResponse> criar(@Valid @RequestBody ProjetoCriarRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(projetoService.criar(request));
    }

    @GetMapping
    @Operation(summary = "Lista projetos com paginação e filtros")
    public Page<ProjetoResponse> listar(
            @RequestParam(required = false) String nome,
            @RequestParam(required = false) StatusProjeto status,
            @PageableDefault(size = 10, sort = "id") Pageable pageable
    ) {
        return projetoService.listar(nome, status, pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca um projeto por ID")
    public ProjetoResponse buscarPorId(@PathVariable Long id) {
        return projetoService.buscarPorId(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza dados básicos de um projeto")
    public ProjetoResponse atualizar(
            @PathVariable Long id,
            @Valid @RequestBody ProjetoAtualizarRequest request
    ) {
        return projetoService.atualizar(id, request);
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Altera o status de um projeto respeitando a sequência")
    public ProjetoResponse alterarStatus(
            @PathVariable Long id,
            @Valid @RequestBody ProjetoStatusRequest request
    ) {
        return projetoService.alterarStatus(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Exclui um projeto quando a regra permitir")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        projetoService.excluir(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/membros/{membroId}")
    @Operation(summary = "Associa um membro ao projeto")
    public ProjetoResponse adicionarMembro(@PathVariable Long id, @PathVariable Long membroId) {
        return projetoService.adicionarMembro(id, membroId);
    }

    @DeleteMapping("/{id}/membros/{membroId}")
    @Operation(summary = "Remove um membro do projeto")
    public ProjetoResponse removerMembro(@PathVariable Long id, @PathVariable Long membroId) {
        return projetoService.removerMembro(id, membroId);
    }
}
