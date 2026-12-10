package com.capgemini.conferir_cartao_fiscal;

import com.capgemini.conferir_cartao_fiscal.service.ProcessamentoLoteService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class Inicializador implements CommandLineRunner {

    private static final Logger log =
            LoggerFactory.getLogger(
                    Inicializador.class);

    private final ProcessamentoLoteService processamentoLoteService;

    public Inicializador(ProcessamentoLoteService processamentoLoteService) {

        this.processamentoLoteService =
                processamentoLoteService;
    }

    @Override
    public void run(String... args) throws Exception {

        try {

            processamentoLoteService.executar();

            log.info(
                    "Execução concluída com sucesso.");

        } catch (Exception e) {

            log.error(
                    "Falha crítica na execução.",
                    e);
        }
    }
}