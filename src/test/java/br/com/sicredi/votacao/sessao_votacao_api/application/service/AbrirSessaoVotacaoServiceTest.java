package br.com.sicredi.votacao.sessao_votacao_api.application.service;

import br.com.sicredi.votacao.sessao_votacao_api.application.port.out.PautaRepositoryPort;
import br.com.sicredi.votacao.sessao_votacao_api.application.port.out.SessaoVotacaoRepositoryPort;
import br.com.sicredi.votacao.sessao_votacao_api.domain.exception.PautaNaoEncontradaException;
import br.com.sicredi.votacao.sessao_votacao_api.domain.model.Pauta;
import br.com.sicredi.votacao.sessao_votacao_api.domain.model.SessaoVotacao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AbrirSessaoVotacaoServiceTest {
    
    @Mock
    private PautaRepositoryPort pautaRepository;
    
    @Mock
    private SessaoVotacaoRepositoryPort sessaoVotacaoRepository;
    
    @InjectMocks
    private AbrirSessaoVotacaoService abrirSessaoVotacaoService;
    
    private UUID pautaId;
    private Pauta pauta;
    
    @BeforeEach
    void setUp() {
        pautaId = UUID.randomUUID();
        pauta = Pauta.builder()
                .id(pautaId)
                .titulo("Pauta Teste")
                .descricao("Descrição")
                .dataCriacao(LocalDateTime.now())
                .build();
    }
    
    @Test
    void deveAbrirSessaoComDuracaoPadrao() {
        when(pautaRepository.buscarPorId(pautaId)).thenReturn(Optional.of(pauta));
        when(sessaoVotacaoRepository.salvar(any(SessaoVotacao.class))).thenAnswer(invocation -> {
            SessaoVotacao sessao = invocation.getArgument(0);
            return sessao;
        });
        
        UUID sessaoId = abrirSessaoVotacaoService.executar(pautaId, null);
        
        assertNotNull(sessaoId);
        verify(pautaRepository, times(1)).buscarPorId(pautaId);
        verify(sessaoVotacaoRepository, times(1)).salvar(any(SessaoVotacao.class));
    }
    
    @Test
    void deveAbrirSessaoComDuracaoEspecificada() {
        Duration duracao = Duration.ofMinutes(5);
        
        when(pautaRepository.buscarPorId(pautaId)).thenReturn(Optional.of(pauta));
        when(sessaoVotacaoRepository.salvar(any(SessaoVotacao.class))).thenAnswer(invocation -> {
            SessaoVotacao sessao = invocation.getArgument(0);
            return sessao;
        });
        
        UUID sessaoId = abrirSessaoVotacaoService.executar(pautaId, duracao);
        
        assertNotNull(sessaoId);
        verify(pautaRepository, times(1)).buscarPorId(pautaId);
        verify(sessaoVotacaoRepository, times(1)).salvar(any(SessaoVotacao.class));
    }
    
    @Test
    void deveLancarExcecaoQuandoPautaNaoEncontrada() {
        when(pautaRepository.buscarPorId(pautaId)).thenReturn(Optional.empty());
        
        assertThrows(PautaNaoEncontradaException.class, () -> {
            abrirSessaoVotacaoService.executar(pautaId, null);
        });
        
        verify(sessaoVotacaoRepository, never()).salvar(any());
    }
}
