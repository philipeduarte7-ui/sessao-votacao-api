package br.com.sicredi.votacao.sessao_votacao_api.domain.exception;

public class PautaNaoEncontradaException extends RuntimeException {
    
    public PautaNaoEncontradaException(String message) {
        super(message);
    }
}
