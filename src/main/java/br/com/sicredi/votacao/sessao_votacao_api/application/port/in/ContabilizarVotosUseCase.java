package br.com.sicredi.votacao.sessao_votacao_api.application.port.in;

import br.com.sicredi.votacao.sessao_votacao_api.application.dto.ResultadoVotacaoDTO;

import java.util.UUID;

public interface ContabilizarVotosUseCase {
    
    ResultadoVotacaoDTO executar(UUID pautaId);
}
