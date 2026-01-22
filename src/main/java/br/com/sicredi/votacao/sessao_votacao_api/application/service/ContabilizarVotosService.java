package br.com.sicredi.votacao.sessao_votacao_api.application.service;

import br.com.sicredi.votacao.sessao_votacao_api.application.dto.ResultadoVotacaoDTO;
import br.com.sicredi.votacao.sessao_votacao_api.application.port.in.ContabilizarVotosUseCase;
import br.com.sicredi.votacao.sessao_votacao_api.application.port.out.SessaoVotacaoRepositoryPort;
import br.com.sicredi.votacao.sessao_votacao_api.application.port.out.VotoRepositoryPort;
import br.com.sicredi.votacao.sessao_votacao_api.domain.exception.SessaoVotacaoNaoEncontradaException;
import br.com.sicredi.votacao.sessao_votacao_api.domain.model.ResultadoVotacao;
import br.com.sicredi.votacao.sessao_votacao_api.domain.model.Voto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ContabilizarVotosService implements ContabilizarVotosUseCase {
    
    private final SessaoVotacaoRepositoryPort sessaoVotacaoRepository;
    private final VotoRepositoryPort votoRepository;

    @Override
    @Transactional(readOnly = true)
    public ResultadoVotacaoDTO executar(UUID pautaId) {
        log.info("Contabilizando votos para pauta: {}", pautaId);
        
        var sessao = sessaoVotacaoRepository.buscarPorPautaId(pautaId)
                .orElseThrow(() -> {
                    log.warn("Sessão de votação não encontrada para pauta: {}", pautaId);
                    return new SessaoVotacaoNaoEncontradaException(
                            "Sessão de votação não encontrada para pauta: " + pautaId);
                });
        
        List<Voto> votos = votoRepository.buscarPorSessaoVotacaoId(sessao.getId());
        
        long votosSim = votos.stream()
                .filter(v -> v.getTipoVoto() == Voto.TipoVoto.SIM)
                .count();
        
        long votosNao = votos.stream()
                .filter(v -> v.getTipoVoto() == Voto.TipoVoto.NAO)
                .count();
        
        ResultadoVotacao resultado = new ResultadoVotacao(
                sessao.getPautaId(),
                sessao.getId(),
                votos.size(),
                votosSim,
                votosNao
        );
        
        log.info("Votos contabilizados. Total: {}, Sim: {}, Não: {}, Resultado: {}", 
                resultado.getTotalVotos(), 
                resultado.getVotosSim(), 
                resultado.getVotosNao(),
                resultado.getResultado());
        
        return new ResultadoVotacaoDTO(
                resultado.getPautaId(),
                resultado.getSessaoVotacaoId(),
                resultado.getTotalVotos(),
                resultado.getVotosSim(),
                resultado.getVotosNao(),
                resultado.getResultado()
        );
    }
}
