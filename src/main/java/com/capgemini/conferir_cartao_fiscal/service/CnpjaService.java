package com.capgemini.conferir_cartao_fiscal.service;

import com.capgemini.conferir_cartao_fiscal.model.dto.CnpjaResponse;
import com.capgemini.conferir_cartao_fiscal.model.dto.LojaExcel;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;

@Service
public class CnpjaService {

    private final LojaExcel lojaExcel;

    private static final Logger log =
            LoggerFactory.getLogger(
                    ProcessamentoLoteService.class);

    private final ObjectMapper objectMapper =
            new ObjectMapper();

    public CnpjaService(LojaExcel lojaExcel) {
        this.lojaExcel = lojaExcel;
    }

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

        }catch (Exception e) {

            log.error(
                    "Nenhuma fonte retornou dados para o CNPJ {}",
                    lojaExcel.getCnpj(),
                    e);

            throw new RuntimeException(
                    "Não foi possível consultar o CNPJ "
                            + lojaExcel.getCnpj(),
                    e);
        }
    }
}