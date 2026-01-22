package br.com.sicredi.votacao.sessao_votacao_api.application.port.in;

import br.com.sicredi.votacao.sessao_votacao_api.application.dto.PautaDTO;

import java.util.UUID;

public interface CadastrarPautaUseCase {
    
    UUID executar(PautaDTO pautaDTO);
}
