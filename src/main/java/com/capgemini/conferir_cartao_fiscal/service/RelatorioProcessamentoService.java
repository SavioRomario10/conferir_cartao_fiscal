package com.capgemini.conferir_cartao_fiscal.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;

@Service
public class RelatorioProcessamentoService {

    @Value("${app.logs}")
    private String arquivoLogs;

    private static final String ARQUIVO =
            "logs/resultado_lote.txt";

    public void registrar(String mensagem)
            throws IOException {

        Files.createDirectories(
                Path.of(arquivoLogs));

        Files.writeString(
                Path.of(ARQUIVO),
                mensagem + System.lineSeparator(),
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND);
    }

    public void iniciarProcessamento()
            throws IOException {

        registrar("========================================");

        registrar("PROCESSAMENTO INICIADO");

        registrar(LocalDateTime.now().toString());

        registrar("========================================");
    }

    public void finalizarProcessamento(int sucesso, int erro) throws IOException {

        registrar("========================================");

        registrar("SUCESSOS: " + sucesso);

        registrar("ERROS: " + erro);

        registrar("========================================");

        registrar("");
    }

    public void registrarSucesso(
            String sigla,
            String origemConsulta)
            throws IOException {

        registrar(
                sigla
                        + " - OK - "
                        + origemConsulta);
    }

    public void registrarErro(
            String sigla,
            Exception e)
            throws IOException {

        registrar(
                sigla
                        + " - ERRO - "
                        + e.getMessage());
    }
}