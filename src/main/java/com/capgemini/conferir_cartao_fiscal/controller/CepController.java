package com.capgemini.conferir_cartao_fiscal.controller;

import com.capgemini.conferir_cartao_fiscal.model.DTO.ViaCepResponse;
import com.capgemini.conferir_cartao_fiscal.service.CepService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/cep")
public class CepController {

    private final CepService service;

    public CepController(
            CepService service) {
        this.service = service;
    }

    @GetMapping(
            value = "/{cep}",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ViaCepResponse buscar(
            @PathVariable String cep) {

        return service.consultar(cep);
    }
}