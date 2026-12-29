package com.capgemini.conferir_cartao_fiscal.util;

import java.nio.file.Path;

public final class CaminhoAplicacaoUtils {

    private CaminhoAplicacaoUtils() {
        // Impede a instanciação da classe utilitária.
    }

    /**
     * Resolve um caminho a partir do diretório-base da aplicação.
     *
     * Caminhos absolutos são preservados.
     * Caminhos relativos são resolvidos a partir do diretório-base.
     *
     * @param diretorioBase diretório-base da aplicação
     * @param caminhoInformado caminho relativo ou absoluto
     * @return caminho absoluto normalizado
     */
    public static Path resolver(
            Path diretorioBase,
            String caminhoInformado) {

        if (diretorioBase == null) {
            throw new IllegalArgumentException(
                    "Diretório-base não informado.");
        }

        if (caminhoInformado == null
                || caminhoInformado.isBlank()) {

            throw new IllegalArgumentException(
                    "Caminho não informado.");
        }

        Path caminho = Path.of(caminhoInformado);

        if (caminho.isAbsolute()) {
            return caminho.normalize();
        }

        return diretorioBase
                .toAbsolutePath()
                .normalize()
                .resolve(caminho)
                .normalize();
    }
}