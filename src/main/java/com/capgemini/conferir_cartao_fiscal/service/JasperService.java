package com.capgemini.conferir_cartao_fiscal.service;

import com.capgemini.conferir_cartao_fiscal.model.Empresa;
import com.capgemini.conferir_cartao_fiscal.util.CnpjUtils;
import net.sf.jasperreports.engine.JREmptyDataSource;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

@Service
public class JasperService {

    @Value("${app.pdfs}")
    private String arquivoPdf;

    @Value("${app.report}")
    private String pathReports;

    public String gerarPdf(Empresa empresa) throws Exception {

        File arquivoRelatorio =
                new File(pathReports);

        if (!arquivoRelatorio.exists()) {

            throw new RuntimeException(
                    "Relatório não encontrado: "
                            + arquivoRelatorio.getAbsolutePath());
        }

        JasperReport report =
                JasperCompileManager.compileReport(
                        arquivoRelatorio.getAbsolutePath());

        Map<String, Object> parametros =
                new HashMap<>();

        parametros.put(
                "NOME_LOJA",
                empresa.getSigla());

        parametros.put(
                "CNPJ",
                CnpjUtils.formatar(
                        empresa.getCnpj()));

        parametros.put(
                "INSCRICAO_ESTADUAL",
                empresa.getInscricaoEstadual());

        parametros.put(
                "NOME_EMPRESARIAL",
                empresa.getNomeEmpresarial());

        parametros.put(
                "CEP",
                empresa.getCep());

        parametros.put(
                "BAIRRO",
                empresa.getBairro());

        parametros.put(
                "LOGRADOURO",
                empresa.getLogradouro());

        parametros.put(
                "NUMERO",
                empresa.getNumero());

        parametros.put(
                "COMPLEMENTO",
                empresa.getComplemento());

        parametros.put(
                "UF",
                empresa.getUf());

        parametros.put(
                "MUNICIPIO",
                empresa.getMunicipio());

        parametros.put(
                "CODIGO_UF",
                empresa.getCodigoUf());

        parametros.put(
                "CODIGO_MUNICIPIO",
                empresa.getCodigoMunicipio());

        JasperPrint jasperPrint =
                JasperFillManager.fillReport(
                        report,
                        parametros,
                        new JREmptyDataSource()
                );

        File pasta = new File(arquivoPdf);

        if (!pasta.exists()) {
            pasta.mkdirs();
        }

        Files.createDirectories(
                Paths.get(arquivoPdf));

        if (empresa.getSigla() == null
                || empresa.getSigla().isBlank()) {

            throw new IllegalArgumentException(
                    "Sigla da loja não informada.");
        }

        String nomeArquivo =
                arquivoPdf + "/"
                        + empresa.getSigla()
                        .replace("/", "-")
                        .replace("\\", "-")
                        .replace(":", "-")
                        .trim()
                        + ".pdf";

        JasperExportManager.exportReportToPdfFile(
                jasperPrint,
                nomeArquivo
        );

        return nomeArquivo;
    }
}