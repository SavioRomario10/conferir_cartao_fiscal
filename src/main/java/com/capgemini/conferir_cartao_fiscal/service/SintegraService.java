package com.capgemini.conferir_cartao_fiscal.service;

import com.capgemini.conferir_cartao_fiscal.model.Empresa;
import org.springframework.stereotype.Service;

import org.springframework.web.client.RestClient;

@Service
public class SintegraService {

    private final RestClient restClient =
            RestClient.create();

    public Empresa consultar(String cnpj) {

        String url =
                "https://sua-api?cnpj=" + cnpj;

        return restClient.get()
                .uri(url)
                .retrieve()
                .body(Empresa.class);
    }
}