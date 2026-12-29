package com.capgemini.conferir_cartao_fiscal.service;

import com.capgemini.conferir_cartao_fiscal.exception.PlanilhaInvalidaException;
import com.capgemini.conferir_cartao_fiscal.model.Empresa;
import com.capgemini.conferir_cartao_fiscal.model.dto.LojaExcel;
import com.capgemini.conferir_cartao_fiscal.model.dto.ProgressoProcessamento;
import com.capgemini.conferir_cartao_fiscal.model.dto.ResultadoProcessamento;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Consumer;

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
    private final BloqueioLojaService bloqueioLojaService;

    public ProcessamentoLoteService(
            EmpresaService empresaService,
            ExcelService excelService,
            JasperService jasperService,
            RelatorioProcessamentoService relatorioService,
            JsonCartaoFiscalService jsonCartaoFiscalService,
            Validator validator,
            CsvService csvService,
            BloqueioLojaService bloqueioLojaService) {

        this.empresaService = empresaService;
        this.excelService = excelService;
        this.jasperService = jasperService;
        this.relatorioService = relatorioService;
        this.jsonCartaoFiscalService = jsonCartaoFiscalService;
        this.validator = validator;
        this.csvService = csvService;
        this.bloqueioLojaService = bloqueioLojaService;
    }

    // Execução padrão
    public ResultadoProcessamento executar() throws Exception {

        return processarLote(
                arquivoExcel,
                pastaSaidaPadrao,
                false,
                null);
    }

    // Arquivo personalizado
    public ResultadoProcessamento executar(String caminhoArquivo)
            throws Exception {

        return processarLote(
                caminhoArquivo,
                pastaSaidaPadrao,
                false,
                null);
    }

    // Arquivo e destino personalizados
    public ResultadoProcessamento executar(
            String caminhoArquivo,
            String pastaDestino) throws Exception {

        return processarLote(
                caminhoArquivo,
                pastaDestino,
                false,
                null);
    }

    // Modo automático: PDF + JSON
    public ResultadoProcessamento executar(
            String caminhoArquivo,
            String pastaDestino,
            boolean gerarJson) throws Exception {

        return processarLote(
                caminhoArquivo,
                pastaDestino,
                gerarJson,
                null);
    }

    // Arquivo com callback de progresso
    public ResultadoProcessamento executar(
            String caminhoArquivo,
            String pastaDestino,
            Consumer<ProgressoProcessamento> callback)
            throws Exception {

        return processarLote(
                caminhoArquivo,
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

    // Dados diretos com opção de JSON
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

    // Leitura de Excel ou CSV
    private ResultadoProcessamento processarLote(
            String caminhoArquivo,
            String pastaDestino,
            boolean gerarJson,
            Consumer<ProgressoProcessamento> callback)
            throws Exception {

        List<LojaExcel> lojas;

        try {

            String caminhoNormalizado =
                    caminhoArquivo.toLowerCase(Locale.ROOT);

            if (caminhoNormalizado.endsWith(".csv")) {

                lojas = csvService.lerArquivo(caminhoArquivo);

            } else if (caminhoNormalizado.endsWith(".xlsx")) {

                lojas = excelService.lerPlanilha(caminhoArquivo);

            } else {

                throw new IllegalArgumentException(
                        "Formato não suportado. Utilize .xlsx ou .csv.");
            }

            if (lojas == null || lojas.isEmpty()) {

                throw new IllegalArgumentException(
                        "O arquivo não possui lojas para processamento.");
            }

        } catch (Exception e) {

            log.error(
                    "Erro ao ler ou validar o arquivo: {}",
                    caminhoArquivo,
                    e);

            throw new PlanilhaInvalidaException(
                    "Arquivo inválido: " + e.getMessage(),
                    e);
        }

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
                "Diretório principal de saída: {}",
                diretorioSaida.toAbsolutePath());

        relatorioService.iniciarProcessamento();

        for (LojaExcel loja : lojas) {

            boolean sucessoLoja = false;
            String mensagem = "";

            Path arquivoPdf = null;
            Path arquivoTxt = null;

            boolean erroRegistrado = false;

            try (BloqueioLojaService.BloqueioLoja bloqueio =
                         bloqueioLojaService.adquirirBloqueio(
                                 loja.getSigla(),
                                 pastaDestino)) {

                try {

                    // Localiza os arquivos da loja
                    arquivoPdf = obterArquivoLoja(
                            diretorioSaida,
                            "pdfs",
                            loja.getSigla(),
                            ".pdf");

                    arquivoTxt = obterArquivoLoja(
                            diretorioSaida,
                            "txt",
                            loja.getSigla(),
                            ".txt");

                    // Remove arquivos antigos antes do processamento
                    removerArquivosLoja(
                            arquivoPdf,
                            arquivoTxt,
                            gerarJson);

                    // Validação com Hibernate Validator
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

                    // Validação dos campos obrigatórios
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

                    // Consulta os dados da empresa
                    Empresa empresa =
                            empresaService.montarEmpresa(loja);

                    log.info(
                            "Gerando PDF da loja {}",
                            empresa.getSigla());

                    // Gera PDF
                    String caminhoPdfGerado =
                            jasperService.gerarPdf(
                                    empresa,
                                    pastaDestino);

                    // Gera JSON somente no modo automático
                    if (gerarJson) {

                        String caminhoTxtGerado =
                                jsonCartaoFiscalService.gerarTxt(
                                        empresa,
                                        pastaDestino);

                        log.info(
                                "JSON da loja {} gerado: {}",
                                empresa.getSigla(),
                                caminhoTxtGerado);
                    }

                    // Registra sucesso
                    relatorioService.registrarSucesso(
                            empresa.getSigla(),
                            empresa.getOrigemConsulta());

                    sucesso++;

                    sucessoLoja = true;
                    mensagem = "PDF gerado com sucesso.";

                    log.info(
                            "PDF gerado com sucesso: {}",
                            caminhoPdfGerado);

                } catch (Exception e) {

                    log.error(
                            "Erro ao processar loja {}",
                            loja.getSigla(),
                            e);

                    // Limpeza enquanto o bloqueio ainda está ativo
                    try {

                        if (arquivoPdf != null) {
                            Files.deleteIfExists(arquivoPdf);
                        }

                        if (gerarJson && arquivoTxt != null) {
                            Files.deleteIfExists(arquivoTxt);
                        }

                    } catch (Exception erroLimpeza) {

                        log.error(
                                "Falha ao limpar arquivos da loja {}",
                                loja.getSigla(),
                                erroLimpeza);
                    }

                    erro++;
                    mensagem = e.getMessage();

                    // Marca antes de registrar para evitar duplicidade
                    erroRegistrado = true;

                    relatorioService.registrarErro(
                            loja.getSigla(),
                            e);
                }

            } catch (Exception e) {

                // Falha na aquisição/liberação do bloqueio
                // ou no registro do erro interno.
                if (!erroRegistrado && !sucessoLoja) {

                    erro++;
                    mensagem = e.getMessage();

                    log.error(
                            "Falha no bloqueio ou processamento da loja {}",
                            loja.getSigla(),
                            e);

                    erroRegistrado = true;

                    relatorioService.registrarErro(
                            loja.getSigla(),
                            e);

                } else {

                    log.error(
                            "Falha adicional após o processamento da loja {}",
                            loja.getSigla(),
                            e);
                }
            }

            // Atualiza o progresso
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

    // Localiza arquivos de uma loja
    private Path obterArquivoLoja(
            Path diretorioSaida,
            String subpasta,
            String sigla,
            String extensao) {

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

        return diretorioSaida
                .resolve(subpasta)
                .resolve(nomeSeguro + extensao);
    }

    // Remove arquivos antigos da loja
    private void removerArquivosLoja(
            Path arquivoPdf,
            Path arquivoTxt,
            boolean gerarJson) throws Exception {

        Files.deleteIfExists(arquivoPdf);

        if (gerarJson) {
            Files.deleteIfExists(arquivoTxt);
        }
    }
}