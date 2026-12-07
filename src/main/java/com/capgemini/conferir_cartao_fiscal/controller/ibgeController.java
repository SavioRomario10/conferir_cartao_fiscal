package com.capgemini.conferir_cartao_fiscal.controller;

import com.capgemini.conferir_cartao_fiscal.service.IbgeService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/ibge")
public class ibgeController {

    private IbgeService ibgeService;

    public ibgeController(IbgeService ibgeService) {
        this.ibgeService = ibgeService;
    }

    @GetMapping("/codigo")
    public Integer codigo() {

        return ibgeService.obterCodigoMunicipio(
                "SP",
                "SAO PAULO"
        );
    }
}
