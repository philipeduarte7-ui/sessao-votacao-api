package br.com.sicredi.votacao.sessao_votacao_api.infrastructure.web.controller;

import br.com.sicredi.votacao.sessao_votacao_api.application.dto.ResultadoVotacaoDTO;
import br.com.sicredi.votacao.sessao_votacao_api.application.port.in.ContabilizarVotosUseCase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ResultadoController.class)
class ResultadoControllerIntegrationTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @MockBean
    private ContabilizarVotosUseCase contabilizarVotosUseCase;
    
    @Test
    void deveObterResultadoComSucesso() throws Exception {
        UUID pautaId = UUID.randomUUID();
        UUID sessaoId = UUID.randomUUID();
        
        ResultadoVotacaoDTO resultado = new ResultadoVotacaoDTO(
                pautaId,
                sessaoId,
                10L,
                6L,
                4L,
                "APROVADA"
        );
        
        when(contabilizarVotosUseCase.executar(pautaId)).thenReturn(resultado);
        
        mockMvc.perform(get("/api/v1/resultados/pautas/" + pautaId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pautaId").value(pautaId.toString()))
                .andExpect(jsonPath("$.sessaoVotacaoId").value(sessaoId.toString()))
                .andExpect(jsonPath("$.totalVotos").value(10))
                .andExpect(jsonPath("$.votosSim").value(6))
                .andExpect(jsonPath("$.votosNao").value(4))
                .andExpect(jsonPath("$.resultado").value("APROVADA"));
    }
    
    @Test
    void deveRetornarErroQuandoSessaoNaoEncontrada() throws Exception {
        UUID pautaId = UUID.randomUUID();
        
        when(contabilizarVotosUseCase.executar(pautaId))
                .thenThrow(new br.com.sicredi.votacao.sessao_votacao_api.domain.exception.SessaoVotacaoNaoEncontradaException("Sessão não encontrada"));
        
        mockMvc.perform(get("/api/v1/resultados/pautas/" + pautaId))
                .andExpect(status().isNotFound());
    }
}
