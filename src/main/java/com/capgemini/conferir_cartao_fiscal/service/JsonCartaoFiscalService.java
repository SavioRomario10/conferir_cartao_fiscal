package com.capgemini.conferir_cartao_fiscal.service;

import com.capgemini.conferir_cartao_fiscal.model.Empresa;
import com.capgemini.conferir_cartao_fiscal.util.CnpjUtils;
import com.fasterxml.jackson.databind.json.JsonMapper;
import org.springframework.stereotype.Service;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

import com.capgemini.conferir_cartao_fiscal.util.InscricaoEstadualUtils;

@Service
public class JsonCartaoFiscalService {

    private final JsonMapper jsonMapper =
            JsonMapper.builder().build();

    public String gerarTxt(
            Empresa empresa,
            String pastaDestino) throws Exception {

        if (empresa == null) {
            throw new IllegalArgumentException(
                    "Empresa não informada.");
        }

        if (pastaDestino == null || pastaDestino.isBlank()) {
            throw new IllegalArgumentException(
                    "Pasta de destino não informada.");
        }

        String sigla = empresa.getSigla();

        if (sigla == null || sigla.isBlank()) {
            throw new IllegalArgumentException(
                    "Sigla da loja não informada.");
        }

        String nomeSeguro = sigla
                .replaceAll("[\\\\/:*?\"<>|]", "-")
                .trim();

        if (nomeSeguro.isBlank()
                || nomeSeguro.equals(".")
                || nomeSeguro.equals("..")) {
            throw new IllegalArgumentException(
                    "Sigla inválida para nome de arquivo.");
        }

        String cnpjLimpo =
                CnpjUtils.limpar(empresa.getCnpj());

        if (cnpjLimpo == null
                || !cnpjLimpo.matches("\\d{14}")) {

            throw new IllegalArgumentException(
                    "CNPJ inválido para geração do JSON.");
        }

        Map<String, Object> dados = new LinkedHashMap<>();

        dados.put("nomeLoja", empresa.getSigla());
        dados.put("cnpj", cnpjLimpo);
        dados.put("inscricaoEstadual", InscricaoEstadualUtils.limpar(
                        empresa.getInscricaoEstadual()));
        dados.put("nomeEmpresarial", empresa.getNomeEmpresarial());
        dados.put("cep", empresa.getCep());
        dados.put("bairro", empresa.getBairro());
        dados.put("logradouro", empresa.getLogradouro());
        dados.put("numero", empresa.getNumero());
        dados.put("complemento", empresa.getComplemento());
        dados.put("uf", empresa.getUf());
        dados.put("municipio", empresa.getMunicipio());
        dados.put("codigoUf", empresa.getCodigoUf());
        dados.put("codigoMunicipio", empresa.getCodigoMunicipio());

        Path diretorio = Path.of(pastaDestino, "txt");
        Files.createDirectories(diretorio);

        Path arquivo = diretorio.resolve(nomeSeguro + ".txt");

        jsonMapper.writerWithDefaultPrettyPrinter()
                .writeValue(arquivo.toFile(), dados);

        return arquivo.toString();
    }
}