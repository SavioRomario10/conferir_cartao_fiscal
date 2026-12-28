package com.capgemini.conferir_cartao_fiscal.service;

import com.capgemini.conferir_cartao_fiscal.model.dto.LojaExcel;
import com.capgemini.conferir_cartao_fiscal.util.CnpjUtils;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

@Service
public class CsvService {

    public List<LojaExcel> lerArquivo(String caminho)
            throws Exception {

        Path arquivo = Path.of(caminho);

        if (!Files.isRegularFile(arquivo)) {
            throw new IllegalArgumentException(
                    "Arquivo CSV não encontrado: " + caminho);
        }

        String primeiraLinha;

        try (var linhas = Files.lines(
                arquivo, StandardCharsets.UTF_8)) {

            primeiraLinha = linhas.findFirst().orElse("");
        }

        if (primeiraLinha.startsWith("\uFEFF")) {
            primeiraLinha = primeiraLinha.substring(1);
        }

        char separador = primeiraLinha.contains(";") ? ';' : ',';

        CSVFormat formato = CSVFormat.DEFAULT.builder()
                .setDelimiter(separador)
                .setHeader()
                .setSkipHeaderRecord(true)
                .setIgnoreSurroundingSpaces(true)
                .get();

        List<LojaExcel> lojas = new ArrayList<>();

        try (var reader = Files.newBufferedReader(
                arquivo, StandardCharsets.UTF_8);
             CSVParser parser = formato.parse(reader)) {

            for (CSVRecord registro : parser) {

                if (registro.size() != 3) {
                    throw new IllegalArgumentException(
                            "CSV inválido na linha "
                                    + registro.getRecordNumber());
                }

                String sigla = registro.get(0).trim();
                String cnpj = CnpjUtils.limpar(
                        registro.get(1).trim());
                String ie = registro.get(2).trim();

                if (sigla.isBlank()
                        && (cnpj == null || cnpj.isBlank())
                        && ie.isBlank()) {
                    continue;
                }

                lojas.add(new LojaExcel(cnpj, ie, sigla));
            }
        }

        return lojas;
    }
}