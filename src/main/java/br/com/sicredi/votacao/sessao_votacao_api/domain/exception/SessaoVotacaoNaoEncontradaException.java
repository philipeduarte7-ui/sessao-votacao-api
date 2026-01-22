package br.com.sicredi.votacao.sessao_votacao_api.domain.exception;

public class SessaoVotacaoNaoEncontradaException extends RuntimeException {
    
    public SessaoVotacaoNaoEncontradaException(String message) {
        super(message);
    }
}
