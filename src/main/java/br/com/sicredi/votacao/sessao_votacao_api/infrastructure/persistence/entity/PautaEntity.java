package br.com.sicredi.votacao.sessao_votacao_api.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "pauta")
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PautaEntity {
    
    @Id
    private UUID id;
    
    @Column(nullable = false)
    private String titulo;
    
    @Column(columnDefinition = "TEXT")
    private String descricao;
    
    @Column(nullable = false)
    private LocalDateTime dataCriacao;
}
