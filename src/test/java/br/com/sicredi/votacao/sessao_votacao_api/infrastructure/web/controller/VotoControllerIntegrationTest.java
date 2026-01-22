package br.com.sicredi.votacao.sessao_votacao_api.infrastructure.web.controller;

import br.com.sicredi.votacao.sessao_votacao_api.application.port.in.RegistrarVotoUseCase;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(VotoController.class)
class VotoControllerIntegrationTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @MockBean
    private RegistrarVotoUseCase registrarVotoUseCase;
    
    @Test
    void deveRegistrarVotoComSucesso() throws Exception {
        UUID sessaoId = UUID.randomUUID();
        String cpf = "19839091069";
        String tipoVoto = "SIM";
        
        doNothing().when(registrarVotoUseCase).executar(any());
        
        String requestBody = String.format(
                "{\"sessaoVotacaoId\": \"%s\", \"cpfAssociado\": \"%s\", \"tipoVoto\": \"%s\"}",
                sessaoId, cpf, tipoVoto
        );
        
        mockMvc.perform(post("/api/v1/votos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated());
    }
    
    @Test
    void deveRetornarErroQuandoDadosInvalidos() throws Exception {
        String requestBody = "{\"sessaoVotacaoId\": null, \"cpfAssociado\": \"\", \"tipoVoto\": \"\"}";
        
        mockMvc.perform(post("/api/v1/votos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }
    
    @Test
    void deveRetornarErroQuandoSessaoNaoEncontrada() throws Exception {
        UUID sessaoId = UUID.randomUUID();
        String cpf = "19839091069";
        String tipoVoto = "SIM";
        
        doThrow(new br.com.sicredi.votacao.sessao_votacao_api.domain.exception.SessaoVotacaoNaoEncontradaException("Sessão não encontrada"))
                .when(registrarVotoUseCase).executar(any());
        
        String requestBody = String.format(
                "{\"sessaoVotacaoId\": \"%s\", \"cpfAssociado\": \"%s\", \"tipoVoto\": \"%s\"}",
                sessaoId, cpf, tipoVoto
        );
        
        mockMvc.perform(post("/api/v1/votos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isNotFound());
    }
}
