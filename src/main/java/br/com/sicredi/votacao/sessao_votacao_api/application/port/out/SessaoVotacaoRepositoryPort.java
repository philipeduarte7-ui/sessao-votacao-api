package br.com.sicredi.votacao.sessao_votacao_api.application.port.out;

import br.com.sicredi.votacao.sessao_votacao_api.domain.model.SessaoVotacao;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SessaoVotacaoRepositoryPort {
    
    SessaoVotacao salvar(SessaoVotacao sessaoVotacao);
    
    Optional<SessaoVotacao> buscarPorId(UUID id);
    
    Optional<SessaoVotacao> buscarPorPautaId(UUID pautaId);
    
    List<SessaoVotacao> buscarSessoesAbertasParaEncerrar(LocalDateTime agora);
}
