package br.com.sicredi.votacao.sessao_votacao_api.infrastructure.persistence.adapter;

import br.com.sicredi.votacao.sessao_votacao_api.application.port.out.PautaRepositoryPort;
import br.com.sicredi.votacao.sessao_votacao_api.domain.model.Pauta;
import br.com.sicredi.votacao.sessao_votacao_api.infrastructure.persistence.entity.PautaEntity;
import br.com.sicredi.votacao.sessao_votacao_api.infrastructure.persistence.repository.PautaJpaRepository;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class PautaRepositoryAdapter implements PautaRepositoryPort {
    
    private final PautaJpaRepository jpaRepository;
    private final EntityManager entityManager;

    @Override
    public Pauta salvar(Pauta pauta) {
        PautaEntity entity = toEntity(pauta);
        
        // Se é uma nova entidade, usar persist para garantir insert
        if (pauta.getId() == null || !jpaRepository.existsById(pauta.getId())) {
            entityManager.persist(entity);
            entityManager.flush();
        } else {
            // Se já existe, fazer merge
            entity = jpaRepository.save(entity);
        }
        
        return toDomain(entity);
    }
    
    @Override
    public Optional<Pauta> buscarPorId(UUID id) {
        return jpaRepository.findById(id)
                .map(this::toDomain);
    }
    
    private PautaEntity toEntity(Pauta pauta) {
        return PautaEntity.builder()
                .id(pauta.getId())
                .titulo(pauta.getTitulo())
                .descricao(pauta.getDescricao())
                .dataCriacao(pauta.getDataCriacao())
                .build();
    }
    
    private Pauta toDomain(PautaEntity entity) {
        return Pauta.builder()
                .id(entity.getId())
                .titulo(entity.getTitulo())
                .descricao(entity.getDescricao())
                .dataCriacao(entity.getDataCriacao())
                .build();
    }
}
