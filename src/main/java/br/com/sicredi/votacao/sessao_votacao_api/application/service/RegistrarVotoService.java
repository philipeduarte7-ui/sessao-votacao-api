package br.com.sicredi.votacao.sessao_votacao_api.application.service;

import br.com.sicredi.votacao.sessao_votacao_api.application.dto.VotoDTO;
import br.com.sicredi.votacao.sessao_votacao_api.application.port.in.RegistrarVotoUseCase;
import br.com.sicredi.votacao.sessao_votacao_api.application.port.out.SessaoVotacaoRepositoryPort;
import br.com.sicredi.votacao.sessao_votacao_api.application.port.out.ValidadorAssociadoPort;
import br.com.sicredi.votacao.sessao_votacao_api.application.port.out.VotoRepositoryPort;
import br.com.sicredi.votacao.sessao_votacao_api.domain.exception.AssociadoJaVotouException;
import br.com.sicredi.votacao.sessao_votacao_api.domain.exception.AssociadoNaoAptoException;
import br.com.sicredi.votacao.sessao_votacao_api.domain.exception.SessaoVotacaoEncerradaException;
import br.com.sicredi.votacao.sessao_votacao_api.domain.exception.SessaoVotacaoNaoEncontradaException;
import br.com.sicredi.votacao.sessao_votacao_api.domain.model.SessaoVotacao;
import br.com.sicredi.votacao.sessao_votacao_api.domain.model.Voto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class RegistrarVotoService implements RegistrarVotoUseCase {
    
    private final SessaoVotacaoRepositoryPort sessaoVotacaoRepository;
    private final VotoRepositoryPort votoRepository;
    private final ValidadorAssociadoPort validadorAssociado;

    @Override
    @Transactional
    public void executar(VotoDTO votoDTO) {
        log.info("Registrando voto. Sessão: {}, CPF: {}, Tipo: {}", 
                votoDTO.sessaoVotacaoId(), votoDTO.cpfAssociado(), votoDTO.tipoVoto());
        
        SessaoVotacao sessao = sessaoVotacaoRepository.buscarPorId(votoDTO.sessaoVotacaoId())
                .orElseThrow(() -> {
                    log.warn("Sessão de votação não encontrada: {}", votoDTO.sessaoVotacaoId());
                    return new SessaoVotacaoNaoEncontradaException(
                            "Sessão de votação não encontrada: " + votoDTO.sessaoVotacaoId());
                });
        
        if (!sessao.estaAberta()) {
            log.warn("Tentativa de voto em sessão encerrada: {}", votoDTO.sessaoVotacaoId());
            throw new SessaoVotacaoEncerradaException(
                    "Sessão de votação está encerrada: " + votoDTO.sessaoVotacaoId());
        }
        
        if (votoRepository.existeVotoPorSessaoECpf(votoDTO.sessaoVotacaoId(), votoDTO.cpfAssociado())) {
            log.warn("Associado já votou nesta sessão. CPF: {}, Sessão: {}", 
                    votoDTO.cpfAssociado(), votoDTO.sessaoVotacaoId());
            throw new AssociadoJaVotouException(
                    "Associado já votou nesta sessão: " + votoDTO.cpfAssociado());
        }
        
        if (!validadorAssociado.associadoPodeVotar(votoDTO.cpfAssociado())) {
            log.warn("Associado não está apto para votar. CPF: {}", votoDTO.cpfAssociado());
            throw new AssociadoNaoAptoException(
                    "Associado não está apto para votar: " + votoDTO.cpfAssociado());
        }
        
        Voto.TipoVoto tipoVoto = Voto.TipoVoto.valueOf(votoDTO.tipoVoto().toUpperCase());
        
        Voto voto = Voto.builder()
                .id(UUID.randomUUID())
                .sessaoVotacaoId(votoDTO.sessaoVotacaoId())
                .cpfAssociado(votoDTO.cpfAssociado())
                .tipoVoto(tipoVoto)
                .dataVoto(LocalDateTime.now())
                .build();
        
        votoRepository.salvar(voto);
        
        log.info("Voto registrado com sucesso. ID: {}", voto.getId());
    }
}
