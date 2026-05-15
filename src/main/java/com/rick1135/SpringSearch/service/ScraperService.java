package com.rick1135.SpringSearch.service;

import com.rick1135.SpringSearch.dto.GupyJobDTO;
import com.rick1135.SpringSearch.dto.GupyResponseDTO;
import com.rick1135.SpringSearch.model.Vaga;
import com.rick1135.SpringSearch.repository.VagaRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.time.LocalDateTime;

@Service
public class ScraperService {
    private final VagaRepository vagaRepository;
    private final TelegramService telegramService;
    private final RestClient restClient;
    private final String jobName;
    private final String workplaceTypes;
    private final String state;
    private final int limit;

    public ScraperService(
            VagaRepository vagaRepository,
            TelegramService telegramService,
            @Value("${gupy.search.job-name}") String jobName,
            @Value("${gupy.search.workplace-types}") String workplaceTypes,
            @Value("${gupy.search.state}") String state,
            @Value("${gupy.search.limit}") int limit) {
        this.vagaRepository = vagaRepository;
        this.telegramService = telegramService;
        this.jobName = jobName;
        this.workplaceTypes = workplaceTypes;
        this.state = state;
        this.limit = limit;
        this.restClient = RestClient.create("https://portal.gupy.io/api/v1/jobs");
    }

    @Scheduled(
            cron = "${gupy.search.cron}",
            zone = "${app.scheduler.zone}")
    public void buscarVagasGupy() {
        System.out.println("Buscando vagas na Gupy...");

        try {
            GupyResponseDTO response = restClient.get()
                    .uri(uriBuilder -> {
                        uriBuilder
                                .queryParam("jobName", this.jobName)
                                .queryParam("workplaceTypes", this.workplaceTypes)
                                .queryParam("limit", this.limit);

                        if (this.state != null && !this.state.isBlank()) {
                            uriBuilder.queryParam("state", this.state);
                        }

                        return uriBuilder.build();
                    })
                    .retrieve()
                    .body(GupyResponseDTO.class);

            if (response != null && response.data() != null) {
                for (GupyJobDTO job : response.data()) {
                    processarVaga(job);
                }
            }
        } catch (Exception e) {
            System.err.println("Erro ao buscar vagas: " + e.getMessage());
        }
    }

    private void processarVaga(GupyJobDTO job) {
        if (job == null || job.id() == null) {
            return;
        }

        String idVaga = String.valueOf(job.id());

        if (!vagaRepository.existsById(idVaga)) {
            String empresa = job.company() != null && job.company().name() != null
                    ? job.company().name()
                    : "Empresa nao informada";
            String titulo = job.name() != null ? job.name() : "Titulo nao informado";
            String link = job.jobUrl() != null ? job.jobUrl() : "";

            String mensagem = String.format(
                    "<b>NOVA VAGA ENCONTRADA!</b>\n\n" +
                            "<b>Cargo:</b> %s\n" +
                            "<b>Empresa:</b> %s\n" +
                            "<b>Link:</b> %s",
                    escapeHtml(titulo), escapeHtml(empresa), escapeHtml(link)
            );

            if (telegramService.enviarMensagem(mensagem)) {
                Vaga vaga = new Vaga(
                        idVaga,
                        titulo,
                        empresa,
                        link,
                        LocalDateTime.now()
                );
                vagaRepository.save(vaga);
            }
        }
    }

    private String escapeHtml(String value) {
        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }
}
