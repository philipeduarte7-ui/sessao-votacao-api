package br.com.sicredi.votacao.sessao_votacao_api.infrastructure.external.adapter;

import br.com.sicredi.votacao.sessao_votacao_api.application.port.out.ValidadorAssociadoPort;
import br.com.sicredi.votacao.sessao_votacao_api.infrastructure.external.client.UserInfoClient;
import br.com.sicredi.votacao.sessao_votacao_api.infrastructure.external.dto.UserInfoResponse;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ValidadorAssociadoAdapter implements ValidadorAssociadoPort {
    
    private final UserInfoClient userInfoClient;
    
    @Value("${app.validacao-cpf.desabilitar-externa:false}")
    private boolean desabilitarValidacaoExterna;

    @Override
    public boolean associadoPodeVotar(String cpf) {
        // Modo de teste: se a validação externa estiver desabilitada, aceita qualquer CPF válido (formato)
        if (desabilitarValidacaoExterna) {
            log.warn("⚠️ MODO DE TESTE: Validação externa desabilitada. Aceitando CPF: {}", cpf);
            if (cpf == null || cpf.length() != 11 || !cpf.matches("\\d+")) {
                log.warn("CPF inválido (formato): {}", cpf);
                return false;
            }
            return true;
        }
        
        try {
            log.info("Validando associado com CPF: {}", cpf);
            UserInfoResponse response = userInfoClient.buscarUsuario(cpf);
            
            log.info("Resposta da API externa para CPF {}: status={}", cpf, response.status());
            
            boolean podeVotar = "ABLE_TO_VOTE".equals(response.status());
            
            log.info("Validação do associado concluída. CPF: {}, Pode votar: {}", cpf, podeVotar);
            
            return podeVotar;
        } catch (FeignException.NotFound e) {
            log.warn("CPF não encontrado no sistema externo (404): {}", cpf);
            return false;
        } catch (FeignException e) {
            log.error("Erro na chamada à API externa. CPF: {}, Status: {}, Mensagem: {}", 
                    cpf, e.status(), e.getMessage(), e);
            throw new RuntimeException("Erro ao validar associado na API externa: " + e.getMessage(), e);
        } catch (Exception e) {
            log.error("Erro ao validar associado. CPF: {}", cpf, e);
            throw new RuntimeException("Erro ao validar associado: " + e.getMessage(), e);
        }
    }
}
