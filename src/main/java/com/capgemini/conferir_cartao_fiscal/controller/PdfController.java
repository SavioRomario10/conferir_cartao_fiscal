package com.capgemini.conferir_cartao_fiscal.controller;

import com.capgemini.conferir_cartao_fiscal.model.Empresa;
import com.capgemini.conferir_cartao_fiscal.model.dto.ResultadoProcessamento;
import com.capgemini.conferir_cartao_fiscal.service.EmpresaService;
import com.capgemini.conferir_cartao_fiscal.service.JasperService;
import com.capgemini.conferir_cartao_fiscal.service.ProcessamentoLoteService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/pdf")
public class PdfController {

    private final EmpresaService empresaService;
    private final JasperService jasperService;
    private final ProcessamentoLoteService processamentoLoteService;

    public PdfController(
            EmpresaService empresaService,
            JasperService jasperService,
            ProcessamentoLoteService processamentoLoteService) {

        this.empresaService = empresaService;
        this.jasperService = jasperService;
        this.processamentoLoteService = processamentoLoteService;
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

        ResultadoProcessamento resultado =
                processamentoLoteService.executar();

        return """
                PDFs gerados com sucesso: %d
                PDFs com erro: %d
                """.formatted(
                resultado.getSucessos(),
                resultado.getErros());
    }
}