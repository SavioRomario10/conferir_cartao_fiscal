package com.capgemini.conferir_cartao_fiscal.util;

import com.capgemini.conferir_cartao_fiscal.Application;
import org.springframework.boot.system.ApplicationHome;

import java.nio.file.Path;

public final class CaminhoAplicacaoUtils {

    private CaminhoAplicacaoUtils() {
    }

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

    public static Path obterDiretorioBase(String baseDirConfigurado) {

        // Preserva uma configuração explícita.
        if (baseDirConfigurado != null
                && !baseDirConfigurado.isBlank()
                && !baseDirConfigurado.equals(".")) {

            return Path.of(baseDirConfigurado)
                    .toAbsolutePath()
                    .normalize();
        }

        // Identifica a pasta da aplicação.
        ApplicationHome home =
                new ApplicationHome(Application.class);

        Path diretorioBase =
                home.getDir()
                        .toPath()
                        .toAbsolutePath()
                        .normalize();

        // Durante o desenvolvimento, o JAR fica em target.
        if (diretorioBase.getFileName() != null
                && diretorioBase.getFileName()
                .toString()
                .equalsIgnoreCase("target")) {

            diretorioBase = diretorioBase.getParent();
        }

        return diretorioBase;
    }
}