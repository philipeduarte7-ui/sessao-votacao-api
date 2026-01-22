package br.com.sicredi.votacao.sessao_votacao_api.domain.model;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class Pauta {
    
    private UUID id;
    private String titulo;
    private String descricao;
    private LocalDateTime dataCriacao;
    
    public Pauta(UUID id, String titulo, String descricao, LocalDateTime dataCriacao) {
        this.id = id;
        this.titulo = titulo;
        this.descricao = descricao;
        this.dataCriacao = dataCriacao;
        validar();
    }
    
    private void validar() {
        if (titulo == null || titulo.trim().isEmpty()) {
            throw new IllegalArgumentException("Título da pauta é obrigatório");
        }
    }
}
