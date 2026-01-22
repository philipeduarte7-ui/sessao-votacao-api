package br.com.sicredi.votacao.sessao_votacao_api.application.dto;

import java.util.UUID;

public record ResultadoVotacaoDTO(
        UUID pautaId,
        UUID sessaoVotacaoId,
        long totalVotos,
        long votosSim,
        long votosNao,
        String resultado
) {
}
