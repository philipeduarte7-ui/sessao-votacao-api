package br.com.sicredi.votacao.sessao_votacao_api.infrastructure.persistence.repository;

import br.com.sicredi.votacao.sessao_votacao_api.infrastructure.persistence.entity.VotoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface VotoJpaRepository extends JpaRepository<VotoEntity, UUID> {
    
    @Query("SELECT COUNT(v) > 0 FROM VotoEntity v WHERE v.sessaoVotacaoId = :sessaoVotacaoId AND v.cpfAssociado = :cpfAssociado")
    boolean existsBySessaoVotacaoIdAndCpfAssociado(@Param("sessaoVotacaoId") UUID sessaoVotacaoId, 
                                                    @Param("cpfAssociado") String cpfAssociado);
    
    List<VotoEntity> findBySessaoVotacaoId(UUID sessaoVotacaoId);
}
