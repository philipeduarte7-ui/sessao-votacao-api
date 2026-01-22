package br.com.sicredi.votacao.sessao_votacao_api.infrastructure.persistence.adapter;

import br.com.sicredi.votacao.sessao_votacao_api.application.port.out.VotoRepositoryPort;
import br.com.sicredi.votacao.sessao_votacao_api.domain.model.Voto;
import br.com.sicredi.votacao.sessao_votacao_api.infrastructure.persistence.entity.VotoEntity;
import br.com.sicredi.votacao.sessao_votacao_api.infrastructure.persistence.repository.VotoJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class VotoRepositoryAdapter implements VotoRepositoryPort {
    
    private final VotoJpaRepository jpaRepository;

    @Override
    public Voto salvar(Voto voto) {
        VotoEntity entity = toEntity(voto);
        VotoEntity saved = jpaRepository.save(entity);
        return toDomain(saved);
    }
    
    @Override
    public boolean existeVotoPorSessaoECpf(UUID sessaoVotacaoId, String cpfAssociado) {
        return jpaRepository.existsBySessaoVotacaoIdAndCpfAssociado(sessaoVotacaoId, cpfAssociado);
    }
    
    @Override
    public List<Voto> buscarPorSessaoVotacaoId(UUID sessaoVotacaoId) {
        return jpaRepository.findBySessaoVotacaoId(sessaoVotacaoId)
                .stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }
    
    private VotoEntity toEntity(Voto voto) {
        return VotoEntity.builder()
                .id(voto.getId())
                .sessaoVotacaoId(voto.getSessaoVotacaoId())
                .cpfAssociado(voto.getCpfAssociado())
                .tipoVoto(VotoEntity.TipoVoto.valueOf(voto.getTipoVoto().name()))
                .dataVoto(voto.getDataVoto())
                .build();
    }
    
    private Voto toDomain(VotoEntity entity) {
        return Voto.builder()
                .id(entity.getId())
                .sessaoVotacaoId(entity.getSessaoVotacaoId())
                .cpfAssociado(entity.getCpfAssociado())
                .tipoVoto(Voto.TipoVoto.valueOf(entity.getTipoVoto().name()))
                .dataVoto(entity.getDataVoto())
                .build();
    }
}
