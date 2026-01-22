package br.com.sicredi.votacao.sessao_votacao_api.application.service;

import br.com.sicredi.votacao.sessao_votacao_api.application.dto.ResultadoVotacaoDTO;
import br.com.sicredi.votacao.sessao_votacao_api.application.port.out.SessaoVotacaoRepositoryPort;
import br.com.sicredi.votacao.sessao_votacao_api.application.port.out.VotoRepositoryPort;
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
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ContabilizarVotosServiceTest {
    
    @Mock
    private SessaoVotacaoRepositoryPort sessaoVotacaoRepository;
    
    @Mock
    private VotoRepositoryPort votoRepository;
    
    @InjectMocks
    private ContabilizarVotosService contabilizarVotosService;
    
    private UUID pautaId;
    private UUID sessaoId;
    private SessaoVotacao sessao;
    
    @BeforeEach
    void setUp() {
        pautaId = UUID.randomUUID();
        sessaoId = UUID.randomUUID();
        
        LocalDateTime agora = LocalDateTime.now();
        sessao = SessaoVotacao.builder()
                .id(sessaoId)
                .pautaId(pautaId)
                .dataAbertura(agora)
                .dataEncerramento(agora.plus(Duration.ofMinutes(1)))
                .encerrada(false)
                .build();
    }
    
    @Test
    void deveContabilizarVotosComSucesso() {
        List<Voto> votos = Arrays.asList(
                criarVoto("12345678901", Voto.TipoVoto.SIM),
                criarVoto("12345678902", Voto.TipoVoto.SIM),
                criarVoto("12345678903", Voto.TipoVoto.NAO)
        );
        
        when(sessaoVotacaoRepository.buscarPorPautaId(pautaId)).thenReturn(Optional.of(sessao));
        when(votoRepository.buscarPorSessaoVotacaoId(sessaoId)).thenReturn(votos);
        
        ResultadoVotacaoDTO resultado = contabilizarVotosService.executar(pautaId);
        
        assertNotNull(resultado);
        assertEquals(3, resultado.totalVotos());
        assertEquals(2, resultado.votosSim());
        assertEquals(1, resultado.votosNao());
        assertEquals("APROVADA", resultado.resultado());
    }
    
    @Test
    void deveRetornarEmpateQuandoVotosIguais() {
        List<Voto> votos = Arrays.asList(
                criarVoto("12345678901", Voto.TipoVoto.SIM),
                criarVoto("12345678902", Voto.TipoVoto.NAO)
        );
        
        when(sessaoVotacaoRepository.buscarPorPautaId(pautaId)).thenReturn(Optional.of(sessao));
        when(votoRepository.buscarPorSessaoVotacaoId(sessaoId)).thenReturn(votos);
        
        ResultadoVotacaoDTO resultado = contabilizarVotosService.executar(pautaId);
        
        assertEquals("EMPATE", resultado.resultado());
    }
    
    @Test
    void deveLancarExcecaoQuandoSessaoNaoEncontrada() {
        when(sessaoVotacaoRepository.buscarPorPautaId(pautaId)).thenReturn(Optional.empty());
        
        assertThrows(SessaoVotacaoNaoEncontradaException.class, () -> {
            contabilizarVotosService.executar(pautaId);
        });
    }
    
    private Voto criarVoto(String cpf, Voto.TipoVoto tipo) {
        return Voto.builder()
                .id(UUID.randomUUID())
                .sessaoVotacaoId(sessaoId)
                .cpfAssociado(cpf)
                .tipoVoto(tipo)
                .dataVoto(LocalDateTime.now())
                .build();
    }
}
