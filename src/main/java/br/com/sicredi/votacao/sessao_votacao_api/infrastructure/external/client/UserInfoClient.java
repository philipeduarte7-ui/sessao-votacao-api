package br.com.sicredi.votacao.sessao_votacao_api.infrastructure.external.client;

import br.com.sicredi.votacao.sessao_votacao_api.infrastructure.external.dto.UserInfoResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "userInfoClient", url = "https://user-info.herokuapp.com")
public interface UserInfoClient {
    
    @GetMapping("/users/{cpf}")
    UserInfoResponse buscarUsuario(@PathVariable String cpf);
}
