package com.capgemini.conferir_cartao_fiscal.controller;

import com.capgemini.conferir_cartao_fiscal.model.Empresa;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/teste")
public class TestController {

    @GetMapping(
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public Empresa teste() {

        Empresa e = new Empresa();

        e.setCnpj("06990590000123");
        e.setNomeEmpresarial("Google Brasil Internet Ltda");

        return e;
    }

}