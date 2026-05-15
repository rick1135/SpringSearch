package com.rick1135.SpringSearch;

import com.rick1135.SpringSearch.service.TelegramService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class SpringSearchApplication {

	public static void main(String[] args) {
		SpringApplication.run(SpringSearchApplication.class, args);
	}

	@Bean
	public CommandLineRunner testarConexao(
			TelegramService telegramService,
			@Value("${app.telegram.test-on-startup:false}") boolean testOnStartup) {
		return (args) -> {
			if (testOnStartup) {
				telegramService.enviarMensagem("Bot inicializado com sucesso!");
			}
		};
	}

}
