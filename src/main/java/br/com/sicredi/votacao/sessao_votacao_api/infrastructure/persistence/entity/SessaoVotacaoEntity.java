package br.com.sicredi.votacao.sessao_votacao_api.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "sessao_votacao")
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SessaoVotacaoEntity {
    
    @Id
    private UUID id;
    
    @Column(nullable = false)
    private UUID pautaId;
    
    @Column(nullable = false)
    private LocalDateTime dataAbertura;
    
    @Column(nullable = false)
    private LocalDateTime dataEncerramento;
    
    @Column(nullable = false)
    private boolean encerrada;
}
