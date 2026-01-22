package br.com.sicredi.votacao.sessao_votacao_api.application.service;

import br.com.sicredi.votacao.sessao_votacao_api.application.dto.PautaDTO;
import br.com.sicredi.votacao.sessao_votacao_api.application.port.in.CadastrarPautaUseCase;
import br.com.sicredi.votacao.sessao_votacao_api.application.port.out.PautaRepositoryPort;
import br.com.sicredi.votacao.sessao_votacao_api.domain.model.Pauta;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class CadastrarPautaService implements CadastrarPautaUseCase {
    
    private final PautaRepositoryPort pautaRepository;

    @Override
    @Transactional
    public UUID executar(PautaDTO pautaDTO) {
        log.info("Cadastrando nova pauta: {}", pautaDTO.titulo());
        
        Pauta pauta = Pauta.builder()
                .id(UUID.randomUUID())
                .titulo(pautaDTO.titulo())
                .descricao(pautaDTO.descricao())
                .dataCriacao(LocalDateTime.now())
                .build();
        
        Pauta pautaSalva = pautaRepository.salvar(pauta);
        
        log.info("Pauta cadastrada com sucesso. ID: {}", pautaSalva.getId());
        
        return pautaSalva.getId();
    }
}
