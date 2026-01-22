package br.com.sicredi.votacao.sessao_votacao_api.infrastructure.persistence.repository;

import br.com.sicredi.votacao.sessao_votacao_api.infrastructure.persistence.entity.SessaoVotacaoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SessaoVotacaoJpaRepository extends JpaRepository<SessaoVotacaoEntity, UUID> {
    
    Optional<SessaoVotacaoEntity> findByPautaId(UUID pautaId);
    
    @Query("SELECT s FROM SessaoVotacaoEntity s WHERE s.encerrada = false AND s.dataEncerramento <= :agora")
    List<SessaoVotacaoEntity> findSessoesAbertasParaEncerrar(@Param("agora") LocalDateTime agora);
}
