package br.com.sicredi.votacao.sessao_votacao_api.infrastructure.web.controller;

import br.com.sicredi.votacao.sessao_votacao_api.application.port.in.CadastrarPautaUseCase;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PautaController.class)
class PautaControllerIntegrationTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @MockBean
    private CadastrarPautaUseCase cadastrarPautaUseCase;
    
    @Test
    void deveCadastrarPautaComSucesso() throws Exception {
        UUID pautaId = UUID.randomUUID();
        String titulo = "Pauta de Teste";
        String descricao = "Descrição da pauta";
        
        when(cadastrarPautaUseCase.executar(any())).thenReturn(pautaId);
        
        String requestBody = objectMapper.writeValueAsString(
                new br.com.sicredi.votacao.sessao_votacao_api.application.dto.PautaDTO(titulo, descricao)
        );
        
        mockMvc.perform(post("/api/v1/pautas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(pautaId.toString()));
    }
    
    @Test
    void deveRetornarErroQuandoTituloVazio() throws Exception {
        String requestBody = objectMapper.writeValueAsString(
                new br.com.sicredi.votacao.sessao_votacao_api.application.dto.PautaDTO("", "Descrição")
        );
        
        mockMvc.perform(post("/api/v1/pautas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }
    
    @Test
    void deveRetornarErroQuandoTituloNulo() throws Exception {
        String requestBody = "{\"descricao\": \"Descrição\"}";
        
        mockMvc.perform(post("/api/v1/pautas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }
}
