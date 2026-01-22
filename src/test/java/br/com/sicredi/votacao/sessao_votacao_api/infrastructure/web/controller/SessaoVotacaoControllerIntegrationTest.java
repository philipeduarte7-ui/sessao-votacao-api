package br.com.sicredi.votacao.sessao_votacao_api.infrastructure.web.controller;

import br.com.sicredi.votacao.sessao_votacao_api.application.port.in.AbrirSessaoVotacaoUseCase;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(SessaoVotacaoController.class)
class SessaoVotacaoControllerIntegrationTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @MockBean
    private AbrirSessaoVotacaoUseCase abrirSessaoVotacaoUseCase;
    
    @Test
    void deveAbrirSessaoComSucesso() throws Exception {
        UUID pautaId = UUID.randomUUID();
        UUID sessaoId = UUID.randomUUID();
        Long duracaoMinutos = 5L;
        
        when(abrirSessaoVotacaoUseCase.executar(eq(pautaId), any())).thenReturn(sessaoId);
        
        String requestBody = String.format(
                "{\"pautaId\": \"%s\", \"duracaoMinutos\": %d}",
                pautaId, duracaoMinutos
        );
        
        mockMvc.perform(post("/api/v1/sessoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(sessaoId.toString()));
    }
    
    @Test
    void deveAbrirSessaoComDuracaoPadrao() throws Exception {
        UUID pautaId = UUID.randomUUID();
        UUID sessaoId = UUID.randomUUID();
        
        when(abrirSessaoVotacaoUseCase.executar(eq(pautaId), any())).thenReturn(sessaoId);
        
        String requestBody = String.format("{\"pautaId\": \"%s\"}", pautaId);
        
        mockMvc.perform(post("/api/v1/sessoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(sessaoId.toString()));
    }
    
    @Test
    void deveRetornarErroQuandoPautaIdNulo() throws Exception {
        String requestBody = "{\"duracaoMinutos\": 5}";
        
        mockMvc.perform(post("/api/v1/sessoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }
}
