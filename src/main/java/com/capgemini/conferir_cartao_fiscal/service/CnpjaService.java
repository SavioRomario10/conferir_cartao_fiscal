package com.capgemini.conferir_cartao_fiscal.service;

import com.capgemini.conferir_cartao_fiscal.model.dto.CnpjaResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;

@Service
public class CnpjaService {

    private final ObjectMapper objectMapper =
            new ObjectMapper();

    public CnpjaResponse consultar(
            String cnpj) {

        try {

            String url =
                    "https://api.cnpja.com/office/"
                            + cnpj;

            Process process =
                    new ProcessBuilder(
                            "curl",
                            "-s",
                            url)
                            .start();

            StringBuilder json =
                    new StringBuilder();

            try (
                    BufferedReader reader =
                            new BufferedReader(
                                    new InputStreamReader(
                                            process.getInputStream()))
            ) {

                String linha;

                while ((linha = reader.readLine()) != null) {
                    json.append(linha);
                }
            }

            process.waitFor();

            return objectMapper.readValue(
                    json.toString(),
                    CnpjaResponse.class);

        } catch (Exception e) {

            throw new RuntimeException(
                    "Erro ao consultar CNPJA",
                    e);
        }
    }
}