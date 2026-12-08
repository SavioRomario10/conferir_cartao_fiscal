package com.capgemini.conferir_cartao_fiscal.controller;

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

    private final EmpresaService empresaService;
    private final ExcelService excelService;
    private final JasperService jasperService;

    public PdfController(
            EmpresaService empresaService,
            ExcelService excelService,
            JasperService jasperService) {

        this.empresaService = empresaService;
        this.excelService = excelService;
        this.jasperService = jasperService;
    }

    @GetMapping("/{cnpj}")
    public String gerarPdf(
            @PathVariable String cnpj)
            throws Exception {

        Empresa empresa =
                empresaService.buscarEmpresa(cnpj);

        return jasperService.gerarPdf(
                empresa);
    }

    @GetMapping("/lote")
    public String gerarLote()
            throws Exception {

        List<LojaExcel> lojas =
                excelService.lerPlanilha(
                        "entrada/lojas.xlsx");

        StringBuilder resultado =
                new StringBuilder();

        int sucesso = 0;
        int erro = 0;

        for (LojaExcel loja : lojas) {

            try {

                Empresa empresa =
                        empresaService
                                .montarEmpresa(loja);

                jasperService
                        .gerarPdf(empresa);

                sucesso++;

                resultado.append("✅ ")
                        .append(loja.getSigla())
                        .append(" processada com sucesso\n");

            } catch (Exception e) {

                erro++;

                resultado.append("❌ ")
                        .append(loja.getSigla())
                        .append(" - ")
                        .append(e.getMessage())
                        .append("\n");
            }
        }

        resultado.append("\n");
        resultado.append("Sucesso: ")
                .append(sucesso)
                .append("\n");

        resultado.append("Erros: ")
                .append(erro);

        return resultado.toString();
    }
}