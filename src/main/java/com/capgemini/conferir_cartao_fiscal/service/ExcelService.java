package com.capgemini.conferir_cartao_fiscal.service;

import com.capgemini.conferir_cartao_fiscal.model.dto.LojaExcel;
import com.capgemini.conferir_cartao_fiscal.util.CnpjUtils;

import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.FileInputStream;
import java.util.ArrayList;
import java.util.List;

@Service
public class ExcelService {

    @Value("${app.excel}")
    private String arquivoExcel;

    public List<LojaExcel> lerPlanilha(String caminhoArquivo)
            throws Exception {

        List<LojaExcel> lojas = new ArrayList<>();
        DataFormatter formatter = new DataFormatter();

        try (
                FileInputStream fis =
                        new FileInputStream(caminhoArquivo);

                Workbook workbook =
                        new XSSFWorkbook(fis)
        ) {

            Sheet sheet = workbook.getSheetAt(0);

            for (int linha = 1;
                 linha <= sheet.getLastRowNum();
                 linha++) {

                Row row = sheet.getRow(linha);

                if (row == null) {
                    continue;
                }

                String sigla =
                        formatter.formatCellValue(
                                row.getCell(0)).trim();

                String cnpj =
                        formatter.formatCellValue(
                                row.getCell(1)).trim();

                String ie =
                        formatter.formatCellValue(
                                row.getCell(2)).trim();

                if (sigla.isBlank()
                        && cnpj.isBlank()
                        && ie.isBlank()) {
                    continue;
                }

                LojaExcel loja = new LojaExcel();

                loja.setSigla(sigla);
                loja.setCnpj(CnpjUtils.limpar(cnpj));
                loja.setInscricaoEstadual(ie);

                // A validação individual será feita no lote.
                lojas.add(loja);
            }
        }

        return lojas;
    }

    public List<LojaExcel> listarLojas()
            throws Exception {

        return lerPlanilha(arquivoExcel);
    }
}