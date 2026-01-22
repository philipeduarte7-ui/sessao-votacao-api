package br.com.sicredi.votacao.sessao_votacao_api.application.service;

import br.com.sicredi.votacao.sessao_votacao_api.application.dto.VotoDTO;
import br.com.sicredi.votacao.sessao_votacao_api.application.port.out.SessaoVotacaoRepositoryPort;
import br.com.sicredi.votacao.sessao_votacao_api.application.port.out.ValidadorAssociadoPort;
import br.com.sicredi.votacao.sessao_votacao_api.application.port.out.VotoRepositoryPort;
import br.com.sicredi.votacao.sessao_votacao_api.domain.exception.AssociadoJaVotouException;
import br.com.sicredi.votacao.sessao_votacao_api.domain.exception.AssociadoNaoAptoException;
import br.com.sicredi.votacao.sessao_votacao_api.domain.exception.SessaoVotacaoEncerradaException;
import br.com.sicredi.votacao.sessao_votacao_api.domain.exception.SessaoVotacaoNaoEncontradaException;
import br.com.sicredi.votacao.sessao_votacao_api.domain.model.SessaoVotacao;
import br.com.sicredi.votacao.sessao_votacao_api.domain.model.Voto;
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
class RegistrarVotoServiceTest {
    
    @Mock
    private SessaoVotacaoRepositoryPort sessaoVotacaoRepository;
    
    @Mock
    private VotoRepositoryPort votoRepository;
    
    @Mock
    private ValidadorAssociadoPort validadorAssociado;
    
    @InjectMocks
    private RegistrarVotoService registrarVotoService;
    
    private UUID sessaoId;
    private String cpf;
    private VotoDTO votoDTO;
    private SessaoVotacao sessaoAberta;
    
    @BeforeEach
    void setUp() {
        sessaoId = UUID.randomUUID();
        cpf = "12345678901";
        
        votoDTO = new VotoDTO(sessaoId, cpf, "SIM");
        
        LocalDateTime agora = LocalDateTime.now();
        sessaoAberta = SessaoVotacao.builder()
                .id(sessaoId)
                .pautaId(UUID.randomUUID())
                .dataAbertura(agora)
                .dataEncerramento(agora.plus(Duration.ofMinutes(1)))
                .encerrada(false)
                .build();
    }
    
    @Test
    void deveRegistrarVotoComSucesso() {
        when(sessaoVotacaoRepository.buscarPorId(sessaoId)).thenReturn(Optional.of(sessaoAberta));
        when(votoRepository.existeVotoPorSessaoECpf(sessaoId, cpf)).thenReturn(false);
        when(validadorAssociado.associadoPodeVotar(cpf)).thenReturn(true);
        when(votoRepository.salvar(any(Voto.class))).thenAnswer(invocation -> invocation.getArgument(0));
        
        assertDoesNotThrow(() -> registrarVotoService.executar(votoDTO));
        
        verify(votoRepository, times(1)).salvar(any(Voto.class));
    }
    
    @Test
    void deveLancarExcecaoQuandoSessaoNaoEncontrada() {
        when(sessaoVotacaoRepository.buscarPorId(sessaoId)).thenReturn(Optional.empty());
        
        assertThrows(SessaoVotacaoNaoEncontradaException.class, () -> {
            registrarVotoService.executar(votoDTO);
        });
        
        verify(votoRepository, never()).salvar(any());
    }
    
    @Test
    void deveLancarExcecaoQuandoSessaoEncerrada() {
        SessaoVotacao sessaoEncerrada = SessaoVotacao.builder()
                .id(sessaoId)
                .pautaId(UUID.randomUUID())
                .dataAbertura(LocalDateTime.now().minus(Duration.ofMinutes(10)))
                .dataEncerramento(LocalDateTime.now().minus(Duration.ofMinutes(5)))
                .encerrada(true)
                .build();
        
        when(sessaoVotacaoRepository.buscarPorId(sessaoId)).thenReturn(Optional.of(sessaoEncerrada));
        
        assertThrows(SessaoVotacaoEncerradaException.class, () -> {
            registrarVotoService.executar(votoDTO);
        });
        
        verify(votoRepository, never()).salvar(any());
    }
    
    @Test
    void deveLancarExcecaoQuandoAssociadoJaVotou() {
        when(sessaoVotacaoRepository.buscarPorId(sessaoId)).thenReturn(Optional.of(sessaoAberta));
        when(votoRepository.existeVotoPorSessaoECpf(sessaoId, cpf)).thenReturn(true);
        
        assertThrows(AssociadoJaVotouException.class, () -> {
            registrarVotoService.executar(votoDTO);
        });
        
        verify(votoRepository, never()).salvar(any());
    }
    
    @Test
    void deveLancarExcecaoQuandoAssociadoNaoApto() {
        when(sessaoVotacaoRepository.buscarPorId(sessaoId)).thenReturn(Optional.of(sessaoAberta));
        when(votoRepository.existeVotoPorSessaoECpf(sessaoId, cpf)).thenReturn(false);
        when(validadorAssociado.associadoPodeVotar(cpf)).thenReturn(false);
        
        assertThrows(AssociadoNaoAptoException.class, () -> {
            registrarVotoService.executar(votoDTO);
        });
        
        verify(votoRepository, never()).salvar(any());
    }
}
