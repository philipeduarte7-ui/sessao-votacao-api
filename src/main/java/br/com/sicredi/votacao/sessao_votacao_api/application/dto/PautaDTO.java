package br.com.sicredi.votacao.sessao_votacao_api.application.dto;

import jakarta.validation.constraints.NotBlank;

public record PautaDTO(
        @NotBlank(message = "Título é obrigatório")
        String titulo,
        String descricao
) {
}
