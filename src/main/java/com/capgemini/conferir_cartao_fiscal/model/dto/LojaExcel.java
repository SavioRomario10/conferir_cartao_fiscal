package com.capgemini.conferir_cartao_fiscal.model.dto;

import org.hibernate.validator.constraints.br.CNPJ;

public class LojaExcel {

    private String sigla;
    @CNPJ(message = "CNPJ inválido")
    private String cnpj;
    private String inscricaoEstadual;

    public LojaExcel() {}
    public LojaExcel(String cnpj, String inscricaoEstadual, String sigla) {
        this.cnpj = cnpj;
        this.inscricaoEstadual = inscricaoEstadual;
        this.sigla = sigla;
    }

    public String getSigla() {
        return sigla;
    }
    public void setSigla(String sigla) {
        this.sigla = sigla;
    }
    public String getCnpj() {
        return cnpj;
    }
    public void setCnpj(String cnpj) {
        this.cnpj = cnpj;
    }
    public String getInscricaoEstadual() {
        return inscricaoEstadual;
    }
    public void setInscricaoEstadual(String inscricaoEstadual) {
        this.inscricaoEstadual = inscricaoEstadual;
    }

}