package br.com.sicredi.votacao.sessao_votacao_api.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "voto", 
       uniqueConstraints = @UniqueConstraint(columnNames = {"sessao_votacao_id", "cpf_associado"}))
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VotoEntity {
    
    @Id
    private UUID id;
    
    @Column(name = "sessao_votacao_id", nullable = false)
    private UUID sessaoVotacaoId;
    
    @Column(name = "cpf_associado", nullable = false)
    private String cpfAssociado;
    
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private TipoVoto tipoVoto;
    
    @Column(nullable = false)
    private LocalDateTime dataVoto;
    
    public enum TipoVoto {
        SIM,
        NAO
    }
}
