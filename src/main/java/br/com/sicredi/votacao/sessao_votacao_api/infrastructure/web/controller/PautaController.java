package br.com.sicredi.votacao.sessao_votacao_api.infrastructure.web.controller;

import br.com.sicredi.votacao.sessao_votacao_api.application.dto.PautaDTO;
import br.com.sicredi.votacao.sessao_votacao_api.application.port.in.CadastrarPautaUseCase;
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

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/pautas")
@RequiredArgsConstructor
@Tag(name = "Pautas", description = "Endpoints para gerenciamento de pautas")
public class PautaController {
    
    private final CadastrarPautaUseCase cadastrarPautaUseCase;

    @Operation(
            summary = "Cadastrar nova pauta",
            description = "Cria uma nova pauta para ser votada em uma assembleia"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Pauta cadastrada com sucesso",
                    content = @Content(schema = @Schema(implementation = Map.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Dados inválidos",
                    content = @Content
            )
    })
    @PostMapping
    public ResponseEntity<Map<String, UUID>> cadastrar(@Valid @RequestBody PautaDTO pautaDTO) {
        UUID pautaId = cadastrarPautaUseCase.executar(pautaDTO);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("id", pautaId));
    }
}
