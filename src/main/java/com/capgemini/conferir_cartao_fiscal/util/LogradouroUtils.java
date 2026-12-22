package com.capgemini.conferir_cartao_fiscal.util;

import java.text.Normalizer;
import java.util.Locale;
import java.util.Set;

public final class LogradouroUtils {

    private static final Set<String> TIPOS = Set.of(
            "RUA",
            "AVENIDA",
            "AV",
            "AV.",
            "TRAVESSA",
            "TV",
            "TV.",
            "RODOVIA",
            "ROD",
            "ROD.",
            "PRACA",
            "ALAMEDA",
            "ESTRADA",
            "LARGO",
            "VIELA",
            "PASSAGEM",
            "VIA"
    );

    private LogradouroUtils() {
    }

    public static String normalizar(String valor) {

        if (valor == null || valor.isBlank()) {
            return "";
        }

        return Normalizer.normalize(
                        valor.trim(),
                        Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .replaceAll("\\s+", " ")
                .toUpperCase(Locale.ROOT);
    }

    public static boolean possuiTipo(String logradouro) {

        String texto = normalizar(logradouro);

        if (texto.isBlank()) {
            return false;
        }

        String primeiraPalavra = texto.split("\\s+")[0];

        return TIPOS.contains(primeiraPalavra);
    }

    public static String montar(
            String tipo,
            String logradouro) {

        String nome = normalizar(logradouro);
        String tipoNormalizado = normalizar(tipo);

        if (nome.isBlank()) {
            return "";
        }

        if (tipoNormalizado.isBlank()) {
            return nome;
        }

        if (possuiTipo(nome)) {
            return nome;
        }

        return tipoNormalizado + " " + nome;
    }
}