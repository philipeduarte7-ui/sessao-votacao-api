package br.com.sicredi.votacao.sessao_votacao_api.infrastructure.external.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record UserInfoResponse(
        @JsonProperty("status")
        String status
) {
}
