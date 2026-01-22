package br.com.sicredi.votacao.sessao_votacao_api.domain.exception;

public class AssociadoJaVotouException extends RuntimeException {
    
    public AssociadoJaVotouException(String message) {
        super(message);
    }
}
