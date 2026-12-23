package com.capgemini.conferir_cartao_fiscal.model.dto;

public class ProgressoProcessamento {

    private final int total;
    private final int processadas;
    private final int sucessos;
    private final int erros;
    private final String siglaLoja;
    private final boolean sucessoLoja;

    public ProgressoProcessamento(
            int total,
            int processadas,
            int sucessos,
            int erros,
            String siglaLoja,
            boolean sucessoLoja) {

        this.total = total;
        this.processadas = processadas;
        this.sucessos = sucessos;
        this.erros = erros;
        this.sucessoLoja = sucessoLoja;
        this.siglaLoja = siglaLoja;
    }

    public int getTotal() {
        return total;
    }
    public int getProcessadas() {
        return processadas;
    }
    public int getSucessos() {
        return sucessos;
    }
    public int getErros() {
        return erros;
    }
    public String getSiglaLoja() {
        return siglaLoja;
    }
    public boolean isSucessoLoja() {
        return sucessoLoja;
    }
    public int getPercentual() {

        if (total == 0) {
            return 0;
        }

        return (int) Math.round(
                (processadas * 100.0) / total);
    }
}