package com.capgemini.conferir_cartao_fiscal.service;

import com.capgemini.conferir_cartao_fiscal.exception.PlanilhaInvalidaException;
import com.capgemini.conferir_cartao_fiscal.model.Empresa;
import com.capgemini.conferir_cartao_fiscal.model.dto.LojaExcel;
import com.capgemini.conferir_cartao_fiscal.model.dto.ProgressoProcessamento;
import com.capgemini.conferir_cartao_fiscal.model.dto.ResultadoProcessamento;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.function.Consumer;

import jakarta.validation.Validator;
import jakarta.validation.ConstraintViolation;
import java.util.Set;

@Service
public class ProcessamentoLoteService {

    private static final Logger log =
            LoggerFactory.getLogger(ProcessamentoLoteService.class);

    @Value("${app.excel}")
    private String arquivoExcel;

    @Value("${app.saida}")
    private String pastaSaidaPadrao;

    private final EmpresaService empresaService;
    private final ExcelService excelService;
    private final JasperService jasperService;
    private final RelatorioProcessamentoService relatorioService;
    private final JsonCartaoFiscalService jsonCartaoFiscalService;
    private final Validator validator;
    private final CsvService csvService;

    public ProcessamentoLoteService(
            EmpresaService empresaService,
            ExcelService excelService,
            JasperService jasperService,
            RelatorioProcessamentoService relatorioService,
            JsonCartaoFiscalService jsonCartaoFiscalService,
            Validator validator,
            CsvService csvService) {

        this.empresaService = empresaService;
        this.excelService = excelService;
        this.jasperService = jasperService;
        this.relatorioService = relatorioService;
        this.jsonCartaoFiscalService = jsonCartaoFiscalService;
        this.validator = validator;
        this.csvService = csvService;
    }

    // Execução padrão
    public ResultadoProcessamento executar() throws Exception {
        return processarLote(
                arquivoExcel,
                pastaSaidaPadrao,
                false,
                null);
    }

    // Excel personalizado
    public ResultadoProcessamento executar(String caminhoExcel)
            throws Exception {

        return processarLote(
                caminhoExcel,
                pastaSaidaPadrao,
                false,
                null);
    }

    // Excel e destino personalizados
    public ResultadoProcessamento executar(
            String caminhoExcel,
            String pastaDestino) throws Exception {

        return processarLote(
                caminhoExcel,
                pastaDestino,
                false,
                null);
    }

    // Modo automático: PDF + JSON
    public ResultadoProcessamento executar(
            String caminhoExcel,
            String pastaDestino,
            boolean gerarJson) throws Exception {

        return processarLote(
                caminhoExcel,
                pastaDestino,
                gerarJson,
                null);
    }

    // Excel com callback de progresso
    public ResultadoProcessamento executar(
            String caminhoExcel,
            String pastaDestino,
            Consumer<ProgressoProcessamento> callback)
            throws Exception {

        return processarLote(
                caminhoExcel,
                pastaDestino,
                false,
                callback);
    }

    // Preenchimento manual
    public ResultadoProcessamento executar(
            List<LojaExcel> lojas,
            String pastaDestino) throws Exception {

        return processarLojas(
                lojas,
                pastaDestino,
                false,
                null);
    }

    // Preenchimento manual com callback
    public ResultadoProcessamento executar(
            List<LojaExcel> lojas,
            String pastaDestino,
            Consumer<ProgressoProcessamento> callback)
            throws Exception {

        return processarLojas(
                lojas,
                pastaDestino,
                false,
                callback);
    }

    //Processamento com CSV
    public ResultadoProcessamento executar(
            List<LojaExcel> lojas,
            String pastaDestino,
            boolean gerarJson) throws Exception {

        return processarLojas(
                lojas,
                pastaDestino,
                gerarJson,
                null);
    }

    // Leitura do Excel
    private ResultadoProcessamento processarLote(
            String caminhoExcel,
            String pastaDestino,
            boolean gerarJson,
            Consumer<ProgressoProcessamento> callback)
            throws Exception {

        List<LojaExcel> lojas;

        try {

            String caminhoNormalizado =
                    caminhoExcel.toLowerCase(java.util.Locale.ROOT);

            if (caminhoNormalizado.endsWith(".csv")) {

                lojas = csvService.lerArquivo(caminhoExcel);

            } else if (caminhoNormalizado.endsWith(".xlsx")) {

                lojas = excelService.lerPlanilha(caminhoExcel);

            } else {

                throw new IllegalArgumentException(
                        "Formato não suportado. Utilize .xlsx ou .csv.");
            }

            if (lojas == null || lojas.isEmpty()) {
                throw new IllegalArgumentException(
                        "A planilha não possui lojas para processamento.");
            }

        } catch (Exception e) {

            log.error(
                    "Erro ao ler ou validar a planilha: {}",
                    caminhoExcel, e);

            throw new PlanilhaInvalidaException(
                    "Planilha inválida: " + e.getMessage(), e);
        }


        // Processa as lojas apenas uma vez
        return processarLojas(
                lojas,
                pastaDestino,
                gerarJson,
                callback);
    }

    // Processamento centralizado
    private ResultadoProcessamento processarLojas(
            List<LojaExcel> lojas,
            String pastaDestino,
            boolean gerarJson,
            Consumer<ProgressoProcessamento> callback)
            throws Exception {

        if (lojas == null || lojas.isEmpty()) {
            throw new IllegalArgumentException(
                    "Nenhuma loja informada para processamento.");
        }

        if (pastaDestino == null || pastaDestino.isBlank()) {
            throw new IllegalArgumentException(
                    "Pasta de destino não informada.");
        }

        Path diretorioSaida = Path.of(pastaDestino);
        Files.createDirectories(diretorioSaida);

        if (!Files.isDirectory(diretorioSaida)
                || !Files.isWritable(diretorioSaida)) {

            throw new IllegalStateException(
                    "Pasta de saída indisponível: "
                            + diretorioSaida.toAbsolutePath());
        }

        int sucesso = 0;
        int erro = 0;

        log.info(
                "Iniciando processamento de {} lojas",
                lojas.size());

        log.info(
                "Pasta de saída dos PDFs: {}",
                diretorioSaida.toAbsolutePath());

        relatorioService.iniciarProcessamento();

        for (LojaExcel loja : lojas) {

            boolean sucessoLoja = false;
            String mensagem = "";

            try {

                Set<ConstraintViolation<LojaExcel>> violacoes =
                        validator.validate(loja);

                if (!violacoes.isEmpty()) {

                    String mensagemValidacao =
                            violacoes.iterator()
                                    .next()
                                    .getMessage();

                    throw new IllegalArgumentException(
                            mensagemValidacao);
                }

                if (loja.getSigla() == null
                        || loja.getSigla().isBlank()) {

                    throw new IllegalArgumentException(
                            "Sigla da loja não informada.");
                }

                if (loja.getInscricaoEstadual() == null
                        || loja.getInscricaoEstadual().isBlank()) {

                    throw new IllegalArgumentException(
                            "Inscrição estadual não informada.");
                }

                Empresa empresa =
                        empresaService.montarEmpresa(loja);

                log.info(
                        "Gerando PDF da loja {}",
                        empresa.getSigla());

                String arquivoPdf =
                        jasperService.gerarPdf(
                                empresa,
                                pastaDestino);

                if (gerarJson) {

                    String arquivoTxt =
                            jsonCartaoFiscalService.gerarTxt(
                                    empresa,
                                    pastaDestino);

                    log.info(
                            "JSON da loja {} gerado: {}",
                            empresa.getSigla(),
                            arquivoTxt);
                }

                sucesso++;

                relatorioService.registrarSucesso(
                        empresa.getSigla(),
                        empresa.getOrigemConsulta());

                log.info(
                        "PDF gerado com sucesso: {}",
                        arquivoPdf);

                sucessoLoja = true;
                mensagem = "PDF gerado com sucesso.";

            } catch (Exception e) {

                erro++;

                log.error(
                        "Erro ao processar loja {}",
                        loja.getSigla(),
                        e);

                relatorioService.registrarErro(
                        loja.getSigla(),
                        e);

                mensagem = e.getMessage();
            }

            // Notificação do progresso
            if (callback != null) {

                ProgressoProcessamento progresso =
                        new ProgressoProcessamento(
                                lojas.size(),
                                sucesso + erro,
                                sucesso,
                                erro,
                                loja.getSigla(),
                                sucessoLoja,
                                mensagem);

                callback.accept(progresso);
            }
        }

        relatorioService.finalizarProcessamento(
                sucesso,
                erro);

        log.info(
                "Processamento finalizado. Sucesso: {} Erros: {}",
                sucesso,
                erro);

        return new ResultadoProcessamento(
                erro,
                sucesso);
    }
}