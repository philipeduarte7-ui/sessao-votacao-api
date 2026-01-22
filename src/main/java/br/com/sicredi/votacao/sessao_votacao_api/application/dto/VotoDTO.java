package br.com.sicredi.votacao.sessao_votacao_api.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record VotoDTO(
        @NotNull(message = "ID da sessão de votação é obrigatório")
        UUID sessaoVotacaoId,
        @NotBlank(message = "CPF do associado é obrigatório")
        String cpfAssociado,
        @NotBlank(message = "Tipo de voto é obrigatório")
        String tipoVoto
) {
}
