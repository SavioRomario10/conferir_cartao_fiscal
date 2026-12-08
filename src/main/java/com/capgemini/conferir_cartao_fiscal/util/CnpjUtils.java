package com.capgemini.conferir_cartao_fiscal.util;

public class CnpjUtils {

    public static String limpar(String cnpj) {

        if (cnpj == null) {
            return null;
        }

        return cnpj.replaceAll("\\D", "");
    }

    public static boolean valido(String cnpj) {

        String numero = limpar(cnpj);

        return numero != null
                && numero.length() == 14;
    }

    public static String formatar(String cnpj) {

        String numero = limpar(cnpj);

        if (numero == null
                || numero.length() != 14) {

            return cnpj;
        }

        return numero.replaceFirst(
                "(\\d{2})(\\d{3})(\\d{3})(\\d{4})(\\d{2})",
                "$1.$2.$3/$4-$5"
        );
    }
}