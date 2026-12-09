package com.capgemini.conferir_cartao_fiscal.model.dto;

public class ResultadoProcessamento {

    private int sucessos;
    private int erros;

    public ResultadoProcessamento() {}
    public ResultadoProcessamento(int erros, int sucessos) {
        this.erros = erros;
        this.sucessos = sucessos;
    }

    public int getErros() {
        return erros;
    }
    public void setErros(int erros) {
        this.erros = erros;
    }
    public int getSucessos() {
        return sucessos;
    }
    public void setSucessos(int sucessos) {
        this.sucessos = sucessos;
    }
}