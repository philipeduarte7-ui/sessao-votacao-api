package br.com.sicredi.votacao.sessao_votacao_api.domain.model;

import lombok.Builder;
import lombok.Getter;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class SessaoVotacao {
    
    private UUID id;
    private UUID pautaId;
    private LocalDateTime dataAbertura;
    private LocalDateTime dataEncerramento;
    private boolean encerrada;
    
    private static final Duration DURACAO_PADRAO = Duration.ofMinutes(1);
    
    public SessaoVotacao(UUID id, UUID pautaId, LocalDateTime dataAbertura, 
                         LocalDateTime dataEncerramento, boolean encerrada) {
        this.id = id;
        this.pautaId = pautaId;
        this.dataAbertura = dataAbertura;
        this.dataEncerramento = dataEncerramento;
        this.encerrada = encerrada;
        validar();
    }
    
    public static SessaoVotacao criar(UUID pautaId, Duration duracao) {
        LocalDateTime agora = LocalDateTime.now();
        Duration duracaoFinal = duracao != null ? duracao : DURACAO_PADRAO;
        LocalDateTime encerramento = agora.plus(duracaoFinal);
        
        return SessaoVotacao.builder()
                .id(UUID.randomUUID())
                .pautaId(pautaId)
                .dataAbertura(agora)
                .dataEncerramento(encerramento)
                .encerrada(false)
                .build();
    }
    
    public boolean estaAberta() {
        return !encerrada && LocalDateTime.now().isBefore(dataEncerramento);
    }
    
    public void encerrar() {
        this.encerrada = true;
    }
    
    private void validar() {
        if (pautaId == null) {
            throw new IllegalArgumentException("ID da pauta é obrigatório");
        }
        if (dataAbertura == null) {
            throw new IllegalArgumentException("Data de abertura é obrigatória");
        }
        if (dataEncerramento == null) {
            throw new IllegalArgumentException("Data de encerramento é obrigatória");
        }
        if (dataEncerramento.isBefore(dataAbertura)) {
            throw new IllegalArgumentException("Data de encerramento deve ser posterior à data de abertura");
        }
    }
}
