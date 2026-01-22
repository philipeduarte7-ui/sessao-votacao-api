package br.com.sicredi.votacao.sessao_votacao_api.application.port.out;

import br.com.sicredi.votacao.sessao_votacao_api.domain.model.Voto;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface VotoRepositoryPort {
    
    Voto salvar(Voto voto);
    
    boolean existeVotoPorSessaoECpf(UUID sessaoVotacaoId, String cpfAssociado);
    
    List<Voto> buscarPorSessaoVotacaoId(UUID sessaoVotacaoId);
}
