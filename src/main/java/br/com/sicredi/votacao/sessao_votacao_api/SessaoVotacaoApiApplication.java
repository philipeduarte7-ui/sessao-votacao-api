package br.com.sicredi.votacao.sessao_votacao_api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class SessaoVotacaoApiApplication {

	public static void main(String[] args) {
		SpringApplication.run(SessaoVotacaoApiApplication.class, args);
	}

}
