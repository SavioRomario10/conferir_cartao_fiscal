package com.capgemini.conferir_cartao_fiscal.service;

import com.capgemini.conferir_cartao_fiscal.model.DTO.ViaCepResponse;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class CepService {

    private final RestClient restClient =
            RestClient.create();

    public ViaCepResponse consultar(
            String cep) {

        return restClient.get()
                .uri(
                        "https://viacep.com.br/ws/"
                                + cep +
                                "/json/")
                .retrieve()
                .body(ViaCepResponse.class);
    }
}