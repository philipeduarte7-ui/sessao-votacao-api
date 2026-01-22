package br.com.sicredi.votacao.sessao_votacao_api.application.service;

import br.com.sicredi.votacao.sessao_votacao_api.application.port.in.AbrirSessaoVotacaoUseCase;
import br.com.sicredi.votacao.sessao_votacao_api.application.port.out.PautaRepositoryPort;
import br.com.sicredi.votacao.sessao_votacao_api.application.port.out.SessaoVotacaoRepositoryPort;
import br.com.sicredi.votacao.sessao_votacao_api.domain.exception.PautaNaoEncontradaException;
import br.com.sicredi.votacao.sessao_votacao_api.domain.model.SessaoVotacao;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AbrirSessaoVotacaoService implements AbrirSessaoVotacaoUseCase {
    
    private final PautaRepositoryPort pautaRepository;
    private final SessaoVotacaoRepositoryPort sessaoVotacaoRepository;

    @Override
    @Transactional
    public UUID executar(UUID pautaId, Duration duracao) {
        log.info("Abrindo sessão de votação para pauta: {}", pautaId);
        
        pautaRepository.buscarPorId(pautaId)
                .orElseThrow(() -> {
                    log.warn("Pauta não encontrada: {}", pautaId);
                    return new PautaNaoEncontradaException("Pauta não encontrada: " + pautaId);
                });
        
        Duration duracaoFinal = duracao != null ? duracao : null;
        SessaoVotacao sessao = SessaoVotacao.criar(pautaId, duracaoFinal);
        
        SessaoVotacao sessaoSalva = sessaoVotacaoRepository.salvar(sessao);
        
        log.info("Sessão de votação aberta com sucesso. ID: {}, Duração: {} minutos", 
                sessaoSalva.getId(), 
                duracaoFinal != null ? duracaoFinal.toMinutes() : 1);
        
        return sessaoSalva.getId();
    }
}
