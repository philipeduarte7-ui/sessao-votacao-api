package br.com.sicredi.votacao.sessao_votacao_api.infrastructure.web.controller;

import br.com.sicredi.votacao.sessao_votacao_api.application.dto.ResultadoVotacaoDTO;
import br.com.sicredi.votacao.sessao_votacao_api.application.port.in.ContabilizarVotosUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/resultados")
@RequiredArgsConstructor
@Tag(name = "Resultados", description = "Endpoints para consulta de resultados de votação")
public class ResultadoController {
    
    private final ContabilizarVotosUseCase contabilizarVotosUseCase;

    @Operation(
            summary = "Obter resultado da votação",
            description = "Retorna o resultado da votação de uma pauta, incluindo total de votos, votos a favor, votos contra e o resultado final (APROVADA, REJEITADA ou EMPATE)"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Resultado obtido com sucesso",
                    content = @Content(schema = @Schema(implementation = ResultadoVotacaoDTO.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Sessão de votação não encontrada para a pauta",
                    content = @Content
            )
    })
    @GetMapping("/pautas/{pautaId}")
    public ResponseEntity<ResultadoVotacaoDTO> obterResultado(@PathVariable UUID pautaId) {
        ResultadoVotacaoDTO resultado = contabilizarVotosUseCase.executar(pautaId);
        return ResponseEntity.ok(resultado);
    }
}
