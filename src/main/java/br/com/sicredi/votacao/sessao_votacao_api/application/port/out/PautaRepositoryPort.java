package br.com.sicredi.votacao.sessao_votacao_api.application.port.out;

import br.com.sicredi.votacao.sessao_votacao_api.domain.model.Pauta;

import java.util.Optional;
import java.util.UUID;

public interface PautaRepositoryPort {
    
    Pauta salvar(Pauta pauta);
    
    Optional<Pauta> buscarPorId(UUID id);
}
