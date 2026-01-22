package br.com.sicredi.votacao.sessao_votacao_api.application.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record AbrirSessaoDTO(
        @NotNull(message = "ID da pauta é obrigatório")
        UUID pautaId,
        Long duracaoMinutos
) {
}
