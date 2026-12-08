package com.capgemini.conferir_cartao_fiscal.controller;

import com.capgemini.conferir_cartao_fiscal.model.dto.LojaExcel;
import com.capgemini.conferir_cartao_fiscal.service.ExcelService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/excel")
public class ExcelController {

    private final ExcelService excelService;

    public ExcelController(
            ExcelService excelService) {

        this.excelService = excelService;
    }

    @GetMapping
    public List<LojaExcel> listar()
            throws Exception {

        return excelService.lerPlanilha(
                "entrada/lojas.xlsx");
    }
}