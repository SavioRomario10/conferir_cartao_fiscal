package com.capgemini.conferir_cartao_fiscal;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

import java.util.Arrays;

@SpringBootApplication
public class Application {

    public static void main(String[] args) {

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
}