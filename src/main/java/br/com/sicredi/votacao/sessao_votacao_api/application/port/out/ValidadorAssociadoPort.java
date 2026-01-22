package br.com.sicredi.votacao.sessao_votacao_api.application.port.out;

public interface ValidadorAssociadoPort {
    
    boolean associadoPodeVotar(String cpf);
}
