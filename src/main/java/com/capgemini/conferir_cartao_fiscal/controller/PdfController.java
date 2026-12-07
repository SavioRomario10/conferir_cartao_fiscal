package com.capgemini.conferir_cartao_fiscal.controller;

import com.capgemini.conferir_cartao_fiscal.model.Empresa;
import com.capgemini.conferir_cartao_fiscal.service.EmpresaService;
import com.capgemini.conferir_cartao_fiscal.service.JasperService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/pdf")
public class PdfController {

    private final EmpresaService empresaService;
    private final JasperService jasperService;

    public PdfController(
            EmpresaService empresaService,
            JasperService jasperService) {

        this.empresaService = empresaService;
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
}