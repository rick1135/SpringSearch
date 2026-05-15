package com.rick1135.SpringSearch;

import com.rick1135.SpringSearch.service.TelegramService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class SpringSearchApplication {

	public static void main(String[] args) {
		SpringApplication.run(SpringSearchApplication.class, args);
	}

	@Bean
	public CommandLineRunner testarConexao(TelegramService telegramService) {
		return (args) -> {
			telegramService.enviarMensagem("Bot inicializado com sucesso!");
		};
	}

}
