package br.com.portfolio.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record MembroCriarRequest(
        @Schema(example = "Maria Silva")
        @NotBlank(message = "O nome do membro é obrigatório.")
        String nome,

        @Schema(example = "funcionário")
        @NotBlank(message = "A atribuição do membro é obrigatória.")
        String atribuicao
) {
}
