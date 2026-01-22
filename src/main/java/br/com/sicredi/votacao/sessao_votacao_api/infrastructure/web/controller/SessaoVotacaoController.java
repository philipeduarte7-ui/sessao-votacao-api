package br.com.sicredi.votacao.sessao_votacao_api.infrastructure.web.controller;

import br.com.sicredi.votacao.sessao_votacao_api.application.dto.AbrirSessaoDTO;
import br.com.sicredi.votacao.sessao_votacao_api.application.port.in.AbrirSessaoVotacaoUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/sessoes")
@RequiredArgsConstructor
@Tag(name = "Sessões de Votação", description = "Endpoints para gerenciamento de sessões de votação")
public class SessaoVotacaoController {
    
    private final AbrirSessaoVotacaoUseCase abrirSessaoVotacaoUseCase;

    @Operation(
            summary = "Abrir sessão de votação",
            description = "Abre uma sessão de votação para uma pauta. Se não informar duracaoMinutos, o padrão é 1 minuto."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Sessão aberta com sucesso",
                    content = @Content(schema = @Schema(implementation = Map.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Dados inválidos",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Pauta não encontrada",
                    content = @Content
            )
    })
    @PostMapping
    public ResponseEntity<Map<String, UUID>> abrir(@Valid @RequestBody AbrirSessaoDTO abrirSessaoDTO) {
        Duration duracao = abrirSessaoDTO.duracaoMinutos() != null 
                ? Duration.ofMinutes(abrirSessaoDTO.duracaoMinutos())
                : null;
        
        UUID sessaoId = abrirSessaoVotacaoUseCase.executar(abrirSessaoDTO.pautaId(), duracao);
        
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("id", sessaoId));
    }
}
