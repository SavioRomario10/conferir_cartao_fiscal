package com.capgemini.conferir_cartao_fiscal;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

import java.net.URI;
import java.nio.file.Path;
import java.util.Arrays;

@SpringBootApplication
public class Application {

    public static void main(String[] args) {

        configurarDiretorioBase();

        boolean modoAutomatico =
                Arrays.stream(args)
                        .anyMatch("--auto"::equalsIgnoreCase);

        if (!modoAutomatico) {
            System.setProperty("java.awt.headless", "false");
        }

        ConfigurableApplicationContext context =
                SpringApplication.run(Application.class, args);

        if (modoAutomatico) {

            Inicializador inicializador =
                    context.getBean(Inicializador.class);

            int codigoSaida =
                    inicializador.getCodigoSaida();

            int codigoFinal =
                    SpringApplication.exit(
                            context,
                            () -> codigoSaida);

            System.exit(codigoFinal);
        }
    }

    private static void configurarDiretorioBase() {

        // Diagnóstico temporário
        System.out.println(
                "[DIAGNOSTICO] sun.java.command = "
                        + System.getProperty("sun.java.command"));

        System.out.println(
                "[DIAGNOSTICO] user.dir = "
                        + System.getProperty("user.dir"));

        System.out.println(
                "[DIAGNOSTICO] CodeSource = "
                        + Application.class
                        .getProtectionDomain()
                        .getCodeSource()
                        .getLocation());

        // Preserva a configuração explícita
        String baseConfigurada =
                System.getProperty("app.base-dir");

        if (baseConfigurada != null
                && !baseConfigurada.isBlank()) {
            return;
        }

        try {

            URI localizacao =
                    Application.class
                            .getProtectionDomain()
                            .getCodeSource()
                            .getLocation()
                            .toURI();

            Path caminhoAplicacao =
                    Path.of(localizacao)
                            .toAbsolutePath()
                            .normalize();

            Path diretorioBase;

            if (caminhoAplicacao.toString()
                    .toLowerCase()
                    .endsWith(".jar")) {

                diretorioBase = caminhoAplicacao.getParent();

                if (diretorioBase != null
                        && diretorioBase.getFileName() != null
                        && diretorioBase.getFileName()
                        .toString()
                        .equalsIgnoreCase("target")) {

                    diretorioBase = diretorioBase.getParent();
                }

            } else {

                diretorioBase =
                        Path.of("")
                                .toAbsolutePath()
                                .normalize();
            }

            if (diretorioBase == null) {
                throw new IllegalStateException(
                        "Não foi possível identificar o diretório-base.");
            }

            System.setProperty(
                    "app.base-dir",
                    diretorioBase.toString());

        } catch (Exception e) {

            throw new IllegalStateException(
                    "Falha ao identificar o diretório-base da aplicação.",
                    e);
        }
    }
}