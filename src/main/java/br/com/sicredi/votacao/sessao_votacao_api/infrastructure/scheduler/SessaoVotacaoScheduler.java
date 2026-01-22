package br.com.sicredi.votacao.sessao_votacao_api.infrastructure.scheduler;

import br.com.sicredi.votacao.sessao_votacao_api.application.dto.ResultadoVotacaoDTO;
import br.com.sicredi.votacao.sessao_votacao_api.application.port.in.ContabilizarVotosUseCase;
import br.com.sicredi.votacao.sessao_votacao_api.application.port.out.PublicadorResultadoPort;
import br.com.sicredi.votacao.sessao_votacao_api.application.port.out.SessaoVotacaoRepositoryPort;
import br.com.sicredi.votacao.sessao_votacao_api.domain.model.SessaoVotacao;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationContext;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class SessaoVotacaoScheduler {
    
    private final SessaoVotacaoRepositoryPort sessaoVotacaoRepository;
    private final ContabilizarVotosUseCase contabilizarVotosUseCase;
    private final PublicadorResultadoPort publicadorResultado;
    private final ApplicationContext applicationContext;


    @Scheduled(fixedRate = 10000) // Executa a cada 10 segundos
    public void verificarSessoesEncerradas() {
        log.debug("Verificando sessões de votação para encerramento");
        
        LocalDateTime agora = LocalDateTime.now();
        List<SessaoVotacao> sessoesParaEncerrar = sessaoVotacaoRepository.buscarSessoesAbertasParaEncerrar(agora);
        
        if (sessoesParaEncerrar.isEmpty()) {
            log.debug("Nenhuma sessão para encerrar no momento");
            return;
        }
        
        log.info("Encontradas {} sessão(ões) para encerrar", sessoesParaEncerrar.size());
        
        for (SessaoVotacao sessao : sessoesParaEncerrar) {
            try {
                // Obtém o proxy do Spring para garantir que @Transactional(REQUIRES_NEW) funcione
                SessaoVotacaoScheduler proxy = applicationContext.getBean(SessaoVotacaoScheduler.class);
                proxy.processarEncerramentoSessao(sessao);
            } catch (Exception e) {
                log.error("Erro ao processar encerramento da sessão: {}", sessao.getId(), e);
                // Continua processando outras sessões mesmo se uma falhar
            }
        }
    }
    
    /**
     * Processa o encerramento de uma sessão em uma transação separada.
     * Usa REQUIRES_NEW para garantir que cada sessão seja processada independentemente,
     * evitando que erros em uma sessão afetem outras.
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void processarEncerramentoSessao(SessaoVotacao sessao) {
        if (sessao.isEncerrada()) {
            log.debug("Sessão {} já está encerrada, ignorando", sessao.getId());
            return;
        }
        
        log.info("Processando encerramento da sessão: {} (Pauta: {})", sessao.getId(), sessao.getPautaId());
        
        sessao.encerrar();
        sessaoVotacaoRepository.salvar(sessao);
        
        try {
            ResultadoVotacaoDTO resultado = contabilizarVotosUseCase.executar(sessao.getPautaId());
            publicadorResultado.publicar(resultado);
            log.info("Resultado da sessão {} publicado com sucesso no RabbitMQ. Resultado: {}", 
                    sessao.getId(), resultado.resultado());
        } catch (Exception e) {
            log.error("Erro ao processar resultado da sessão: {}", sessao.getId(), e);
            // Não relança a exceção para não fazer rollback da transação de encerramento
            // O encerramento da sessão já foi salvo, apenas a publicação falhou
        }
    }
}
