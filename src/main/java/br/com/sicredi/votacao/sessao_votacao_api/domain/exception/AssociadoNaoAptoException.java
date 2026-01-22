package br.com.sicredi.votacao.sessao_votacao_api.domain.exception;

public class AssociadoNaoAptoException extends RuntimeException {
    
    public AssociadoNaoAptoException(String message) {
        super(message);
    }
}
