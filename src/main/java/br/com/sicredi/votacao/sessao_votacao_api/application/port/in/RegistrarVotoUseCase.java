package br.com.sicredi.votacao.sessao_votacao_api.application.port.in;

import br.com.sicredi.votacao.sessao_votacao_api.application.dto.VotoDTO;

public interface RegistrarVotoUseCase {
    
    void executar(VotoDTO votoDTO);
}
