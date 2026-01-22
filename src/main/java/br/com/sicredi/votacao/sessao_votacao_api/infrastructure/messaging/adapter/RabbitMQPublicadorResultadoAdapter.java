package br.com.sicredi.votacao.sessao_votacao_api.infrastructure.messaging.adapter;

import br.com.sicredi.votacao.sessao_votacao_api.application.dto.ResultadoVotacaoDTO;
import br.com.sicredi.votacao.sessao_votacao_api.application.port.out.PublicadorResultadoPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class RabbitMQPublicadorResultadoAdapter implements PublicadorResultadoPort {
    
    private final RabbitTemplate rabbitTemplate;
    
    @Value("${spring.rabbitmq.exchange.resultado-votacao:resultado-votacao-exchange}")
    private String exchange;
    
    @Value("${spring.rabbitmq.routing-key.resultado-votacao:resultado.votacao}")
    private String routingKey;

    @Override
    public void publicar(ResultadoVotacaoDTO resultado) {
        try {
            log.info("Publicando resultado da votação. Pauta: {}, Resultado: {}", 
                    resultado.pautaId(), resultado.resultado());
            
            rabbitTemplate.convertAndSend(exchange, routingKey, resultado);
            
            log.info("Resultado da votação publicado com sucesso. Pauta: {}", resultado.pautaId());
        } catch (Exception e) {
            log.error("Erro ao publicar resultado da votação. Pauta: {}", resultado.pautaId(), e);
            throw new RuntimeException("Erro ao publicar resultado: " + e.getMessage(), e);
        }
    }
}
