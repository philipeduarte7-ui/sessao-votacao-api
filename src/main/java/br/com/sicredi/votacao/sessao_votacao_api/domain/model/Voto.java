package br.com.sicredi.votacao.sessao_votacao_api.domain.model;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class Voto {
    
    private UUID id;
    private UUID sessaoVotacaoId;
    private String cpfAssociado;
    private TipoVoto tipoVoto;
    private LocalDateTime dataVoto;
    
    public Voto(UUID id, UUID sessaoVotacaoId, String cpfAssociado, 
                TipoVoto tipoVoto, LocalDateTime dataVoto) {
        this.id = id;
        this.sessaoVotacaoId = sessaoVotacaoId;
        this.cpfAssociado = cpfAssociado;
        this.tipoVoto = tipoVoto;
        this.dataVoto = dataVoto;
        validar();
    }
    
    private void validar() {
        if (sessaoVotacaoId == null) {
            throw new IllegalArgumentException("ID da sessão de votação é obrigatório");
        }
        if (cpfAssociado == null || cpfAssociado.trim().isEmpty()) {
            throw new IllegalArgumentException("CPF do associado é obrigatório");
        }
        if (tipoVoto == null) {
            throw new IllegalArgumentException("Tipo de voto é obrigatório");
        }
    }
    
    public enum TipoVoto {
        SIM,
        NAO
    }
}
