package com.capgemini.conferir_cartao_fiscal.controller;

import com.capgemini.conferir_cartao_fiscal.model.Empresa;
import com.capgemini.conferir_cartao_fiscal.service.EmpresaService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/empresa")
public class EmpresaController {

    private final EmpresaService empresaService;

    public EmpresaController(
            EmpresaService empresaService) {

        this.empresaService = empresaService;
    }

    @GetMapping(
            value = "/{cnpj}",
            produces = "application/json")
    public Empresa consultar(
            @PathVariable String cnpj) {

        return empresaService.buscarEmpresa(
                cnpj);
    }

}