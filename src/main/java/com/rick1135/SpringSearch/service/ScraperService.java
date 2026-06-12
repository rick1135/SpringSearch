package com.rick1135.SpringSearch.service;

import com.rick1135.SpringSearch.dto.GupyJobDTO;
import com.rick1135.SpringSearch.dto.GupyResponseDTO;
import com.rick1135.SpringSearch.model.Vaga;
import com.rick1135.SpringSearch.repository.VagaRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.client.UnknownContentTypeException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ScraperService {
    private final VagaRepository vagaRepository;
    private final TelegramService telegramService;
    private final RestClient restClient;
    private final List<String> jobNames;
    private final String workplaceTypes;
    private final String state;
    private final int limit;
    private final List<String> blockedTitleTerms;

    public ScraperService(
            VagaRepository vagaRepository,
            TelegramService telegramService,
            @Value("${gupy.search.job-names}") List<String> jobNames,
            @Value("${gupy.search.blocked-title-terms:}") List<String> blockedTitleTerms,
            @Value("${gupy.search.workplace-types}") String workplaceTypes,
            @Value("${gupy.search.state}") String state,
            @Value("${gupy.search.limit}") int limit,
            @Value("${gupy.search.base-url}") String baseUrl) {
        this.vagaRepository = vagaRepository;
        this.telegramService = telegramService;
        this.jobNames = jobNames;
        this.blockedTitleTerms = blockedTitleTerms;
        this.workplaceTypes = workplaceTypes;
        this.state = state;
        this.limit = limit;
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36")
                .defaultHeader("Origin", "https://portal.gupy.io")
                .build();
    }

    @Scheduled(
            cron = "${gupy.search.cron}",
            zone = "${app.scheduler.zone}")
    public void buscarVagasGupy() {
        System.out.println("Buscando vagas na Gupy...");
        for(String jobName : jobNames) {
            String termoLimpo = jobName.trim().toLowerCase();
            if (termoLimpo.isBlank()) continue;
            System.out.println("Buscando vagas para " + termoLimpo);
            try {
                GupyResponseDTO response = restClient.get()
                        .uri(uriBuilder -> {
                            uriBuilder
                                    .queryParam("jobName", termoLimpo)
                                    .queryParam("workplaceTypes", this.workplaceTypes)
                                    .queryParam("limit", this.limit);

                            if (this.state != null && !this.state.isBlank()) {
                                uriBuilder.queryParam("state", this.state);
                            }

                            return uriBuilder.build();
                        })
                        .accept(MediaType.APPLICATION_JSON)
                        .retrieve()
                        .body(GupyResponseDTO.class);

                if (response != null && response.data() != null) {
                    for (GupyJobDTO job : response.data()) {
                        processarVaga(job);
                    }
                }
            } catch (UnknownContentTypeException e) {
                System.err.printf(
                        "Erro ao buscar vagas: resposta em formato inesperado (%s). Trecho: %s%n",
                        e.getContentType(),
                        resumirResposta(e.getResponseBodyAsString())
                );
            } catch (RestClientResponseException e) {
                System.err.printf(
                        "Erro ao buscar vagas: HTTP %s. Trecho: %s%n",
                        e.getStatusCode(),
                        resumirResposta(e.getResponseBodyAsString())
                );
            } catch (Exception e) {
                System.err.println("Erro ao buscar vagas: " + e.getMessage());
            }

            try{
                Thread.sleep(1000);
            }catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
        System.out.println("Busca finalizada");
    }

    private void processarVaga(GupyJobDTO job) {
        if (job == null || job.id() == null) {
            return;
        }

        String idVaga = String.valueOf(job.id());

        if (!vagaRepository.existsById(idVaga)) {
            String empresa = obterNomeEmpresa(job);
            String titulo = job.name() != null ? job.name() : "Titulo nao informado";
            if (tituloBloqueado(titulo)) {
                return;
            }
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

    private String obterNomeEmpresa(GupyJobDTO job) {
        if (job.careerPageName() != null && !job.careerPageName().isBlank()) {
            return job.careerPageName();
        }

        if (job.company() != null && job.company().name() != null && !job.company().name().isBlank()) {
            return job.company().name();
        }

        return "Empresa nao informada";
    }

    private String resumirResposta(String responseBody) {
        if (responseBody == null || responseBody.isBlank()) {
            return "sem corpo de resposta";
        }

        String normalized = responseBody.replaceAll("\\s+", " ").trim();
        return normalized.length() <= 300 ? normalized : normalized.substring(0, 300) + "...";
    }

    private boolean tituloBloqueado(String titulo) {
        String tituloNormalizado = titulo.toLowerCase();

        return blockedTitleTerms.stream()
                .map(String::trim)
                .filter(term -> !term.isBlank())
                .map(String::toLowerCase)
                .anyMatch(tituloNormalizado::contains);
    }
}
