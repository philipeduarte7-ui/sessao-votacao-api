package br.com.sicredi.votacao.sessao_votacao_api.application.port.out;

import br.com.sicredi.votacao.sessao_votacao_api.application.dto.ResultadoVotacaoDTO;

public interface PublicadorResultadoPort {
    
    void publicar(ResultadoVotacaoDTO resultado);
}
