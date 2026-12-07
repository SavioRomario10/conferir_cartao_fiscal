package com.capgemini.conferir_cartao_fiscal.controller;

import com.capgemini.conferir_cartao_fiscal.model.DTO.SintegraResponse;
import com.capgemini.conferir_cartao_fiscal.service.SintegraService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/sintegra")
public class SintegraController {

    private final SintegraService service;

    public SintegraController(
            SintegraService service) {

        this.service = service;
    }

    @GetMapping(
            value = "/{cnpj}",
    produces = "application/json")
    public SintegraResponse consultar(
            @PathVariable String cnpj) {

        return service.consultar(cnpj);
    }
}