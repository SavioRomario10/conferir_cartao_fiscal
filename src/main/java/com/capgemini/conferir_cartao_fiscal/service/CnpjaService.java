package com.capgemini.conferir_cartao_fiscal.service;

import com.capgemini.conferir_cartao_fiscal.exception.ApiTemporariamenteIndisponivelException;
import com.capgemini.conferir_cartao_fiscal.model.dto.CnpjaResponse;
import com.capgemini.conferir_cartao_fiscal.util.CnpjUtils;
import com.capgemini.conferir_cartao_fiscal.util.RetryUtils;

import com.fasterxml.jackson.databind.ObjectMapper;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

@Service
public class CnpjaService {

    private static final Logger log =
            LoggerFactory.getLogger(CnpjaService.class);

    private final ObjectMapper objectMapper =
            new ObjectMapper();

    public CnpjaResponse consultar(String cnpj) {

        String cnpjLimpo = CnpjUtils.limpar(cnpj);

        if (cnpjLimpo == null
                || !cnpjLimpo.matches("\\d{14}")) {

            throw new IllegalArgumentException(
                    "CNPJ inválido para consulta.");
        }

        return RetryUtils.executar(
                "Consulta CNPJA",
                () -> consultarUmaVez(cnpjLimpo));
    }

    private CnpjaResponse consultarUmaVez(String cnpj) {

        String url =
                "https://api.cnpja.com/office/" + cnpj;

        try {

            Process processo =
                    new ProcessBuilder(
                            "curl",
                            "--silent",
                            "--show-error",
                            "--connect-timeout", "10",
                            "--max-time", "20",
                            "--write-out", "\nHTTP_STATUS:%{http_code}",
                            url)
                            .redirectErrorStream(true)
                            .start();

            boolean terminou =
                    processo.waitFor(25, TimeUnit.SECONDS);

            if (!terminou) {

                processo.destroyForcibly();

                throw new ApiTemporariamenteIndisponivelException(
                        "Timeout na consulta CNPJA.");
            }

            String resposta =
                    new String(
                            processo.getInputStream().readAllBytes(),
                            StandardCharsets.UTF_8);

            if (processo.exitValue() != 0) {

                throw new ApiTemporariamenteIndisponivelException(
                        "Falha no curl. Código: "
                                + processo.exitValue());
            }

            int indice =
                    resposta.lastIndexOf("HTTP_STATUS:");

            if (indice < 0) {

                throw new ApiTemporariamenteIndisponivelException(
                        "Status HTTP não identificado.");
            }

            String json =
                    resposta.substring(0, indice).trim();

            String statusTexto =
                    resposta.substring(
                            indice + "HTTP_STATUS:".length()).trim();

            int status = Integer.parseInt(statusTexto);

            log.info(
                    "CNPJA respondeu HTTP {} para CNPJ {}",
                    status,
                    cnpj);

            if (status == 429 || status >= 500) {

                throw new ApiTemporariamenteIndisponivelException(
                        "CNPJA retornou HTTP " + status);
            }

            if (status != 200) {

                throw new IllegalStateException(
                        "CNPJA retornou HTTP " + status);
            }

            if (json.isBlank()) {

                throw new ApiTemporariamenteIndisponivelException(
                        "CNPJA retornou resposta vazia.");
            }

            CnpjaResponse response =
                    objectMapper.readValue(
                            json,
                            CnpjaResponse.class);

            if (response == null
                    || response.getCompany() == null
                    || response.getAddress() == null) {

                throw new IllegalStateException(
                        "CNPJA retornou dados empresariais incompletos.");
            }

            return response;

        } catch (ApiTemporariamenteIndisponivelException e) {

            throw e;

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            throw new IllegalStateException(
                    "Consulta CNPJA interrompida.",
                    e);

        } catch (Exception e) {

            throw new IllegalStateException(
                    "Falha ao consultar CNPJA: "
                            + e.getMessage(),
                    e);
        }
    }
}