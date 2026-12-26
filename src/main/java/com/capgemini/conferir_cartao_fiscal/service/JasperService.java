package com.capgemini.conferir_cartao_fiscal.service;

import com.capgemini.conferir_cartao_fiscal.util.InscricaoEstadualUtils;
import com.capgemini.conferir_cartao_fiscal.model.Empresa;
import com.capgemini.conferir_cartao_fiscal.util.CnpjUtils;

import net.sf.jasperreports.engine.JREmptyDataSource;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.util.JRLoader;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

@Service
public class JasperService {

    @Value("${app.saida}")
    private String pastaPdfPadrao;

    @Value("${app.report}")
    private String pathReports;

    public String gerarPdf(Empresa empresa) throws Exception {
        return gerarPdf(empresa, pastaPdfPadrao);
    }

    public String gerarPdf(Empresa empresa, String pastaDestino)
            throws Exception {

        if (empresa == null) {
            throw new IllegalArgumentException(
                    "Empresa não informada.");
        }

        if (empresa.getSigla() == null
                || empresa.getSigla().isBlank()) {
            throw new IllegalArgumentException(
                    "Sigla da loja não informada.");
        }

        if (pastaDestino == null || pastaDestino.isBlank()) {
            throw new IllegalArgumentException(
                    "Pasta de destino não informada.");
        }

        String cnpjLimpo =
                CnpjUtils.limpar(empresa.getCnpj());

        if (cnpjLimpo == null
                || !cnpjLimpo.matches("\\d{14}")) {

            throw new IllegalArgumentException(
                    "CNPJ inválido para geração do PDF.");
        }

        File arquivoRelatorio = new File(pathReports);

        if (!arquivoRelatorio.isFile()) {
            throw new IllegalStateException(
                    "Relatório não encontrado: "
                            + arquivoRelatorio.getAbsolutePath());
        }

        JasperReport report =
                (JasperReport) JRLoader.loadObject(arquivoRelatorio);

        Map<String, Object> parametros = new HashMap<>();

        parametros.put("NOME_LOJA", empresa.getSigla());
        parametros.put("CNPJ", cnpjLimpo);
        parametros.put("INSCRICAO_ESTADUAL", InscricaoEstadualUtils.limpar(
                        empresa.getInscricaoEstadual()));
        parametros.put("NOME_EMPRESARIAL", empresa.getNomeEmpresarial());
        parametros.put("CEP", empresa.getCep());
        parametros.put("BAIRRO", empresa.getBairro());
        parametros.put("LOGRADOURO", empresa.getLogradouro());
        parametros.put("NUMERO", empresa.getNumero());
        parametros.put("COMPLEMENTO", empresa.getComplemento());
        parametros.put("UF", empresa.getUf());
        parametros.put("MUNICIPIO", empresa.getMunicipio());
        parametros.put("CODIGO_UF", empresa.getCodigoUf());
        parametros.put("CODIGO_MUNICIPIO", empresa.getCodigoMunicipio());

        JasperPrint jasperPrint =
                JasperFillManager.fillReport(
                        report,
                        parametros,
                        new JREmptyDataSource());

        Path diretorio = Paths.get(pastaDestino, "pdfs");
        Files.createDirectories(diretorio);

        String siglaSegura = empresa.getSigla()
                .replaceAll("[\\\\/:*?\"<>|]", "-")
                .trim();

        if (siglaSegura.isBlank()
                || siglaSegura.equals(".")
                || siglaSegura.equals("..")) {
            throw new IllegalArgumentException(
                    "Sigla inválida para nome de arquivo.");
        }

        Path arquivoSaida =
                diretorio.resolve(siglaSegura + ".pdf");

        JasperExportManager.exportReportToPdfFile(
                jasperPrint,
                arquivoSaida.toString());

        return arquivoSaida.toString();
    }
}