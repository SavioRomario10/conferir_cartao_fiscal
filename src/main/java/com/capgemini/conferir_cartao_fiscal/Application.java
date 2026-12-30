package com.capgemini.conferir_cartao_fiscal;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

import com.capgemini.conferir_cartao_fiscal.util.CaminhoAplicacaoUtils;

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

        String baseConfigurada =
                System.getProperty("app.base-dir");

        if (baseConfigurada != null
                && !baseConfigurada.isBlank()) {
            return;
        }

        try {

            Path diretorioBase =
                    CaminhoAplicacaoUtils.obterDiretorioBase(
                            baseConfigurada);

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