package com.capgemini.conferir_cartao_fiscal.service;

import com.capgemini.conferir_cartao_fiscal.model.dto.BrasilApiResponse;
import org.springframework.stereotype.Service;

import org.springframework.web.client.RestClient;

@Service
public class BrasilApiService {

    private final RestClient restClient =
            RestClient.create();

    public BrasilApiResponse consultar(
            String cnpj) {

        String url =
                "https://brasilapi.com.br/api/cnpj/v1/" + cnpj;

        return restClient.get()
                .uri(url)
                .retrieve()
                .body(BrasilApiResponse.class);
    }
}