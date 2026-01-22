package br.com.sicredi.votacao.sessao_votacao_api.domain.exception;

public class SessaoVotacaoEncerradaException extends RuntimeException {
    
    public SessaoVotacaoEncerradaException(String message) {
        super(message);
    }
}
