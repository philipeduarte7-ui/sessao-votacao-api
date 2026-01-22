package br.com.sicredi.votacao.sessao_votacao_api.infrastructure.web.controller;

import br.com.sicredi.votacao.sessao_votacao_api.application.dto.ResultadoVotacaoDTO;
import br.com.sicredi.votacao.sessao_votacao_api.application.port.in.ContabilizarVotosUseCase;
import br.com.sicredi.votacao.sessao_votacao_api.application.port.out.PublicadorResultadoPort;
import br.com.sicredi.votacao.sessao_votacao_api.application.port.out.SessaoVotacaoRepositoryPort;
import br.com.sicredi.votacao.sessao_votacao_api.domain.exception.SessaoVotacaoNaoEncontradaException;
import br.com.sicredi.votacao.sessao_votacao_api.domain.model.SessaoVotacao;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
@Tag(name = "Admin", description = "Endpoints administrativos para testes")
public class AdminController {
    
    private final SessaoVotacaoRepositoryPort sessaoVotacaoRepository;
    private final ContabilizarVotosUseCase contabilizarVotosUseCase;
    private final PublicadorResultadoPort publicadorResultado;
    
    @Operation(
            summary = "Encerrar sessão manualmente",
            description = "Força o encerramento de uma sessão de votação e publica o resultado no RabbitMQ. Útil para testes."
    )
    @PostMapping("/sessoes/{sessaoId}/encerrar")
    public ResponseEntity<Map<String, Object>> encerrarSessao(@PathVariable UUID sessaoId) {
        log.info("Encerrando sessão manualmente: {}", sessaoId);
        
        SessaoVotacao sessao = sessaoVotacaoRepository.buscarPorId(sessaoId)
                .orElseThrow(() -> {
                    log.warn("Sessão não encontrada: {}", sessaoId);
                    return new SessaoVotacaoNaoEncontradaException("Sessão não encontrada: " + sessaoId);
                });
        
        if (sessao.isEncerrada()) {
            log.warn("Sessão já está encerrada: {}", sessaoId);
            return ResponseEntity.ok(Map.of(
                    "mensagem", "Sessão já estava encerrada",
                    "sessaoId", sessaoId.toString(),
                    "resultado", "Nenhuma ação necessária"
            ));
        }
        
        // Encerrar sessão
        sessao.encerrar();
        sessaoVotacaoRepository.salvar(sessao);
        
        // Contabilizar votos
        ResultadoVotacaoDTO resultado = contabilizarVotosUseCase.executar(sessao.getPautaId());
        
        // Publicar no RabbitMQ
        publicadorResultado.publicar(resultado);
        
        log.info("Sessão {} encerrada manualmente e resultado publicado no RabbitMQ", sessaoId);
        
        return ResponseEntity.ok(Map.of(
                "mensagem", "Sessão encerrada com sucesso e resultado publicado no RabbitMQ",
                "sessaoId", sessaoId.toString(),
                "resultado", resultado
        ));
    }
    
    @Operation(
            summary = "Encerrar sessão por pauta",
            description = "Força o encerramento da sessão de uma pauta e publica o resultado no RabbitMQ."
    )
    @PostMapping("/pautas/{pautaId}/encerrar-sessao")
    public ResponseEntity<Map<String, Object>> encerrarSessaoPorPauta(@PathVariable UUID pautaId) {
        log.info("Encerrando sessão da pauta: {}", pautaId);
        
        SessaoVotacao sessao = sessaoVotacaoRepository.buscarPorPautaId(pautaId)
                .orElseThrow(() -> {
                    log.warn("Sessão não encontrada para pauta: {}", pautaId);
                    return new SessaoVotacaoNaoEncontradaException("Sessão não encontrada para pauta: " + pautaId);
                });
        
        return encerrarSessao(sessao.getId());
    }
}
