package com.capgemini.conferir_cartao_fiscal.util;

import com.capgemini.conferir_cartao_fiscal.Application;
import org.springframework.boot.system.ApplicationHome;

import java.nio.file.Files;
import java.nio.file.Path;

public final class CaminhoAplicacaoUtils {

    private CaminhoAplicacaoUtils() {
        // Impede a instanciação da classe utilitária.
    }

    /**
     * Resolve caminhos relativos a partir do diretório-base.
     * Caminhos absolutos são preservados.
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

    /**
     * Identifica automaticamente o diretório-base da aplicação.
     *
     * Prioridade:
     * 1. Caminho explícito configurado.
     * 2. Pasta principal da distribuição jpackage.
     * 3. Pasta do projeto quando o JAR está em target.
     * 4. Pasta onde a aplicação está localizada.
     */
    public static Path obterDiretorioBase(String baseDirConfigurado) {

        // Preserva uma configuração explícita.
        if (baseDirConfigurado != null
                && !baseDirConfigurado.isBlank()
                && !baseDirConfigurado.equals(".")) {

            return Path.of(baseDirConfigurado)
                    .toAbsolutePath()
                    .normalize();
        }

        // Identifica a pasta onde o JAR está localizado.
        ApplicationHome home =
                new ApplicationHome(Application.class);

        Path diretorioBase =
                home.getDir()
                        .toPath()
                        .toAbsolutePath()
                        .normalize();

        if (diretorioBase.getFileName() != null) {

            String nomeDiretorio =
                    diretorioBase.getFileName().toString();

            // Desenvolvimento: JAR dentro de target.
            if (nomeDiretorio.equalsIgnoreCase("target")) {

                diretorioBase = diretorioBase.getParent();

                // Distribuição: JAR dentro de app (jpackage).
            } else if (nomeDiretorio.equalsIgnoreCase("app")
                    && diretorioBase.getParent() != null
                    && Files.isDirectory(
                    diretorioBase.getParent().resolve("runtime"))) {

                diretorioBase = diretorioBase.getParent();
            }
        }

        return diretorioBase;
    }
}