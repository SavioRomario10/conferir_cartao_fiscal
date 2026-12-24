package com.capgemini.conferir_cartao_fiscal.util;

public final class InscricaoEstadualUtils {

    private InscricaoEstadualUtils() {
    }

    public static String limpar(String inscricaoEstadual) {

        if (inscricaoEstadual == null) {
            return null;
        }

        return inscricaoEstadual.replaceAll("\\D", "");
    }
}