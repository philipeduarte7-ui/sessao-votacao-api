package br.com.sicredi.votacao.sessao_votacao_api.infrastructure.persistence.repository;

import br.com.sicredi.votacao.sessao_votacao_api.infrastructure.persistence.entity.PautaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface PautaJpaRepository extends JpaRepository<PautaEntity, UUID> {
}
