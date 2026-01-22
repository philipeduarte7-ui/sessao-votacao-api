package br.com.sicredi.votacao.sessao_votacao_api.infrastructure.web.controller;

import br.com.sicredi.votacao.sessao_votacao_api.application.dto.VotoDTO;
import br.com.sicredi.votacao.sessao_votacao_api.application.port.in.RegistrarVotoUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/votos")
@RequiredArgsConstructor
@Tag(name = "Votos", description = "Endpoints para registro de votos")
public class VotoController {
    
    private final RegistrarVotoUseCase registrarVotoUseCase;

    @Operation(
            summary = "Registrar voto",
            description = "Registra o voto de um associado em uma sessão de votação. Cada associado pode votar apenas uma vez por sessão."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Voto registrado com sucesso",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Dados inválidos ou sessão encerrada",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Associado não está apto para votar",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Sessão de votação não encontrada",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Associado já votou nesta sessão",
                    content = @Content
            )
    })
    @PostMapping
    public ResponseEntity<Void> registrar(@Valid @RequestBody VotoDTO votoDTO) {
        registrarVotoUseCase.executar(votoDTO);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
}
