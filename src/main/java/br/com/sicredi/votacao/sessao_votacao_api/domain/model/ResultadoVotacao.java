package br.com.sicredi.votacao.sessao_votacao_api.domain.model;

import lombok.Getter;

import java.util.UUID;

@Getter
public class ResultadoVotacao {
    
    private UUID pautaId;
    private UUID sessaoVotacaoId;
    private long totalVotos;
    private long votosSim;
    private long votosNao;
    private String resultado;
    
    public ResultadoVotacao(UUID pautaId, UUID sessaoVotacaoId, 
                           long totalVotos, long votosSim, long votosNao) {
        this.pautaId = pautaId;
        this.sessaoVotacaoId = sessaoVotacaoId;
        this.totalVotos = totalVotos;
        this.votosSim = votosSim;
        this.votosNao = votosNao;
        this.resultado = calcularResultado();
    }
    
    private String calcularResultado() {
        if (votosSim > votosNao) {
            return "APROVADA";
        } else if (votosNao > votosSim) {
            return "REJEITADA";
        } else {
            return "EMPATE";
        }
    }
}
