package br.com.sicredi.votacao.sessao_votacao_api.application.port.in;

import java.time.Duration;
import java.util.UUID;

public interface AbrirSessaoVotacaoUseCase {
    
    UUID executar(UUID pautaId, Duration duracao);
}
