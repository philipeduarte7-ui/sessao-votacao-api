package br.com.sicredi.votacao.sessao_votacao_api.infrastructure.persistence.adapter;

import br.com.sicredi.votacao.sessao_votacao_api.application.port.out.SessaoVotacaoRepositoryPort;
import br.com.sicredi.votacao.sessao_votacao_api.domain.model.SessaoVotacao;
import br.com.sicredi.votacao.sessao_votacao_api.infrastructure.persistence.entity.SessaoVotacaoEntity;
import br.com.sicredi.votacao.sessao_votacao_api.infrastructure.persistence.repository.SessaoVotacaoJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class SessaoVotacaoRepositoryAdapter implements SessaoVotacaoRepositoryPort {
    
    private final SessaoVotacaoJpaRepository jpaRepository;


    @Override
    public SessaoVotacao salvar(SessaoVotacao sessaoVotacao) {
        SessaoVotacaoEntity entity = toEntity(sessaoVotacao);
        SessaoVotacaoEntity saved = jpaRepository.save(entity);
        return toDomain(saved);
    }
    
    @Override
    public Optional<SessaoVotacao> buscarPorId(UUID id) {
        return jpaRepository.findById(id)
                .map(this::toDomain);
    }
    
    @Override
    public Optional<SessaoVotacao> buscarPorPautaId(UUID pautaId) {
        return jpaRepository.findByPautaId(pautaId)
                .map(this::toDomain);
    }
    
    @Override
    public List<SessaoVotacao> buscarSessoesAbertasParaEncerrar(java.time.LocalDateTime agora) {
        return jpaRepository.findSessoesAbertasParaEncerrar(agora)
                .stream()
                .map(this::toDomain)
                .toList();
    }
    
    private SessaoVotacaoEntity toEntity(SessaoVotacao sessaoVotacao) {
        return SessaoVotacaoEntity.builder()
                .id(sessaoVotacao.getId())
                .pautaId(sessaoVotacao.getPautaId())
                .dataAbertura(sessaoVotacao.getDataAbertura())
                .dataEncerramento(sessaoVotacao.getDataEncerramento())
                .encerrada(sessaoVotacao.isEncerrada())
                .build();
    }
    
    private SessaoVotacao toDomain(SessaoVotacaoEntity entity) {
        return SessaoVotacao.builder()
                .id(entity.getId())
                .pautaId(entity.getPautaId())
                .dataAbertura(entity.getDataAbertura())
                .dataEncerramento(entity.getDataEncerramento())
                .encerrada(entity.isEncerrada())
                .build();
    }
}
