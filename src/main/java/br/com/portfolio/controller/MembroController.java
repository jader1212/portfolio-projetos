package br.com.portfolio.controller;

import br.com.portfolio.dto.MembroCriarRequest;
import br.com.portfolio.dto.MembroResponse;
import br.com.portfolio.service.MembroService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/membros")
@Tag(name = "Membros", description = "API mockada para criar e consultar membros")
public class MembroController {

    private final MembroService membroService;

    public MembroController(MembroService membroService) {
        this.membroService = membroService;
    }

    @PostMapping
    @Operation(summary = "Cria um membro")
    public ResponseEntity<MembroResponse> criar(@Valid @RequestBody MembroCriarRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(membroService.criar(request));
    }

    @GetMapping
    @Operation(summary = "Lista membros")
    public List<MembroResponse> listar() {
        return membroService.listar();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca um membro por ID")
    public MembroResponse buscarPorId(@PathVariable Long id) {
        return membroService.buscarPorId(id);
    }
}
