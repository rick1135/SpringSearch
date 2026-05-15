package com.rick1135.SpringSearch.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class TelegramService {
    private final RestClient restClient;
    private final String botToken;
    private final String chatId;

    public TelegramService(@Value("${telegram.bot.token}") String botToken,
                           @Value("${telegram.chat.id}") String chatId) {
        this.botToken = botToken;
        this.chatId = chatId;
        this.restClient = RestClient.builder()
                .baseUrl("https://api.telegram.org/bot" + botToken)
                .build();
    }

    public boolean enviarMensagem(String mensagem) {
        try{
            this.restClient.post()
                    .uri(uriBuilder -> uriBuilder
                            .path("/sendMessage")
                            .queryParam("chat_id", this.chatId)
                            .queryParam("text", mensagem)
                            .queryParam("parse_mode", "HTML")
                            .build())
                    .retrieve()
                    .toBodilessEntity();
            System.out.println("Vaga enviada no grupo no telegram");
            return true;
        }catch(Exception e){
            System.out.println("Erro ao enviar mensagem: " + e.getMessage());
            return false;
        }
    }
}
