package com.capgemini.conferir_cartao_fiscal.controller;

import com.capgemini.conferir_cartao_fiscal.service.RelatorioProcessamentoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.capgemini.conferir_cartao_fiscal.model.Empresa;
import com.capgemini.conferir_cartao_fiscal.model.dto.LojaExcel;
import com.capgemini.conferir_cartao_fiscal.service.EmpresaService;
import com.capgemini.conferir_cartao_fiscal.service.ExcelService;
import com.capgemini.conferir_cartao_fiscal.service.JasperService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/pdf")
public class PdfController {

    private static final Logger log =
            LoggerFactory.getLogger(
                    PdfController.class);

    private final EmpresaService empresaService;
    private final ExcelService excelService;
    private final JasperService jasperService;
    private final RelatorioProcessamentoService relatorioService;

    public PdfController(
            EmpresaService empresaService,
            JasperService jasperService,
            ExcelService excelService,
            RelatorioProcessamentoService relatorioService) {

        this.empresaService = empresaService;
        this.jasperService = jasperService;
        this.excelService = excelService;
        this.relatorioService = relatorioService;
    }

    @GetMapping("/{cnpj}")
    public String gerarPdf(
            @PathVariable String cnpj)
            throws Exception {

        Empresa empresa =
                empresaService.buscarEmpresa(cnpj);

        return jasperService.gerarPdf(empresa);
    }

    @GetMapping("/lote")
    public String gerarLote()
            throws Exception {

        List<LojaExcel> lojas =
                excelService.lerPlanilha(
                        "entrada/lojas.xlsx");

        log.info(
                "Iniciando processamento de {} lojas",
                lojas.size());

        relatorioService.iniciarProcessamento();

        int sucesso = 0;
        int erro = 0;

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

        relatorioService.finalizarProcessamento(
                sucesso,
                erro);

        log.info(
                "Processamento finalizado. Sucesso: {} Erros: {}",
                sucesso,
                erro);

        return """
                PDFs gerados com sucesso: %d
                PDFs com erro: %d
                """.formatted(
                sucesso,
                erro);
    }
}