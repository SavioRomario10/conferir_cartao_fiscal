package com.capgemini.conferir_cartao_fiscal.service;

import com.capgemini.conferir_cartao_fiscal.model.Empresa;
import com.capgemini.conferir_cartao_fiscal.model.dto.LojaExcel;
import com.capgemini.conferir_cartao_fiscal.model.dto.ResultadoProcessamento;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProcessamentoLoteService {

    @Value("${app.excel}")
    private String arquivoExcel;

    private static final Logger log =
            LoggerFactory.getLogger(
                    ProcessamentoLoteService.class);

    private final EmpresaService empresaService;
    private final ExcelService excelService;
    private final JasperService jasperService;
    private final RelatorioProcessamentoService relatorioService;

    public ProcessamentoLoteService(
            EmpresaService empresaService,
            ExcelService excelService,
            JasperService jasperService,
            RelatorioProcessamentoService relatorioService) {

        this.empresaService = empresaService;
        this.excelService = excelService;
        this.jasperService = jasperService;
        this.relatorioService = relatorioService;
    }

    public ResultadoProcessamento executar() throws Exception {
        return processarLote(arquivoExcel);
    }

    private ResultadoProcessamento processarLote(String caminhoExcel)
            throws Exception {

        int sucesso = 0;
        int erro = 0;

        try {
            List<LojaExcel> lojas =
                    excelService.lerPlanilha(caminhoExcel);

            log.info(
                    "Iniciando processamento de {} lojas",
                    lojas.size());

            relatorioService.iniciarProcessamento();

            sucesso = 0;
            erro = 0;

            for (LojaExcel loja : lojas) {

                try {

                    Empresa empresa =
                            empresaService.montarEmpresa(loja);

                    log.info(
                            "Gerando PDF da loja {}",
                            empresa.getSigla());

                    jasperService.gerarPdf(empresa);

                    sucesso++;

                    relatorioService.registrarSucesso(
                            empresa.getSigla(),
                            empresa.getOrigemConsulta());

                    log.info(
                            "PDF gerado com sucesso: {}.pdf",
                            empresa.getSigla());

                } catch (Exception e) {

                    erro++;

                    relatorioService.registrarErro(
                            loja.getSigla(),
                            e);

                    log.error(
                            "Erro ao processar loja {}",
                            loja.getSigla(),
                            e);
                }
            }
        } catch (Exception e) {

            log.error(
                    "Erro ao ler planilha de entrada",
                    e);

            throw new RuntimeException(
                    "Não foi possível localizar ou ler o arquivo entrada/lojas.xlsx",
                    e);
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

    public ResultadoProcessamento executar(String caminhoExcel)
            throws Exception {

        return processarLote(caminhoExcel);
    }

}