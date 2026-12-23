package com.capgemini.conferir_cartao_fiscal.service;

import com.capgemini.conferir_cartao_fiscal.exception.ApiTemporariamenteIndisponivelException;
import com.capgemini.conferir_cartao_fiscal.model.dto.BrasilApiResponse;
import com.capgemini.conferir_cartao_fiscal.util.CnpjUtils;
import com.capgemini.conferir_cartao_fiscal.util.RetryUtils;

import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.client.ResourceAccessException;

import java.time.Duration;

@Service
public class BrasilApiService {

    private final RestClient restClient;

    public BrasilApiService() {

        SimpleClientHttpRequestFactory factory =
                new SimpleClientHttpRequestFactory();

        factory.setConnectTimeout(Duration.ofSeconds(10));
        factory.setReadTimeout(Duration.ofSeconds(20));

        this.restClient = RestClient.builder()
                .baseUrl("https://brasilapi.com.br")
                .requestFactory(factory)
                .build();
    }

    public BrasilApiResponse consultar(String cnpj) {

        String cnpjLimpo = CnpjUtils.limpar(cnpj);

        if (cnpjLimpo == null
                || !cnpjLimpo.matches("\\d{14}")) {

            throw new IllegalArgumentException(
                    "CNPJ inválido para consulta.");
        }

        return RetryUtils.executar(
                "Consulta BrasilAPI",
                () -> consultarUmaVez(cnpjLimpo));
    }

    private BrasilApiResponse consultarUmaVez(String cnpj) {

        try {

            BrasilApiResponse response =
                    restClient.get()
                            .uri("/api/cnpj/v1/{cnpj}", cnpj)
                            .retrieve()
                            .body(BrasilApiResponse.class);

            if (response == null) {

                throw new ApiTemporariamenteIndisponivelException(
                        "BrasilAPI retornou resposta vazia.");
            }

            return response;

        } catch (RestClientResponseException e) {

            int status = e.getStatusCode().value();

            if (status == 429 || status >= 500) {

                throw new ApiTemporariamenteIndisponivelException(
                        "BrasilAPI retornou HTTP " + status,
                        e);
            }

            throw new IllegalStateException(
                    "BrasilAPI retornou HTTP " + status,
                    e);

        } catch (ResourceAccessException e) {

            throw new ApiTemporariamenteIndisponivelException(
                    "Falha de comunicação com BrasilAPI.",
                    e);
        }
    }
}