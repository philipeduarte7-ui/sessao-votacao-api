package br.com.sicredi.votacao.sessao_votacao_api.application.service;

import br.com.sicredi.votacao.sessao_votacao_api.application.dto.PautaDTO;
import br.com.sicredi.votacao.sessao_votacao_api.application.port.out.PautaRepositoryPort;
import br.com.sicredi.votacao.sessao_votacao_api.domain.model.Pauta;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CadastrarPautaServiceTest {
    
    @Mock
    private PautaRepositoryPort pautaRepository;
    
    @InjectMocks
    private CadastrarPautaService cadastrarPautaService;
    
    private PautaDTO pautaDTO;
    private Pauta pautaSalva;
    
    @BeforeEach
    void setUp() {
        pautaDTO = new PautaDTO("Pauta Teste", "Descrição da pauta teste");
        
        pautaSalva = Pauta.builder()
                .id(UUID.randomUUID())
                .titulo("Pauta Teste")
                .descricao("Descrição da pauta teste")
                .dataCriacao(LocalDateTime.now())
                .build();
    }
    
    @Test
    void deveCadastrarPautaComSucesso() {
        when(pautaRepository.salvar(any(Pauta.class))).thenReturn(pautaSalva);
        
        UUID resultado = cadastrarPautaService.executar(pautaDTO);
        
        assertNotNull(resultado);
        assertEquals(pautaSalva.getId(), resultado);
        verify(pautaRepository, times(1)).salvar(any(Pauta.class));
    }
    
    @Test
    void deveLancarExcecaoQuandoTituloVazio() {
        PautaDTO pautaInvalida = new PautaDTO("", "Descrição");
        
        assertThrows(IllegalArgumentException.class, () -> {
            cadastrarPautaService.executar(pautaInvalida);
        });
    }
}
