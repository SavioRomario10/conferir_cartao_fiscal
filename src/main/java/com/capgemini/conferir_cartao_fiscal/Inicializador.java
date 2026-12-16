package com.capgemini.conferir_cartao_fiscal;

import com.capgemini.conferir_cartao_fiscal.model.dto.ResultadoProcessamento;
import com.capgemini.conferir_cartao_fiscal.service.ProcessamentoLoteService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class Inicializador implements CommandLineRunner {

    private static final Logger log =
            LoggerFactory.getLogger(Inicializador.class);

    private final ProcessamentoLoteService processamentoLoteService;

    public Inicializador(
            ProcessamentoLoteService processamentoLoteService) {

        this.processamentoLoteService = processamentoLoteService;
    }

    @Override
    public void run(String... args) {

        boolean modoAutomatico = false;
        String caminhoExcel = null;

        for (int i = 0; i < args.length; i++) {

            if ("--auto".equalsIgnoreCase(args[i])) {
                modoAutomatico = true;
            }

            if ("--excel".equalsIgnoreCase(args[i])) {

                if (i + 1 >= args.length) {
                    log.error("Caminho do Excel não informado.");
                    return;
                }

                caminhoExcel = args[++i];
            }
        }

        if (!modoAutomatico) {
            log.info("Modo manual selecionado.");
            log.info("Interface gráfica será implementada.");
            return;
        }

        try {

            log.info("Iniciando processamento automático.");

            ResultadoProcessamento resultado;

            if (caminhoExcel != null) {

                resultado = processamentoLoteService
                        .executar(caminhoExcel);

            } else {

                resultado = processamentoLoteService
                        .executar();
            }

            log.info(
                    "Processamento concluído. Sucessos: {} | Erros: {}",
                    resultado.getSucessos(),
                    resultado.getErros());

        } catch (Exception e) {

            log.error(
                    "Falha crítica no processamento automático.",
                    e);
        }
    }
}