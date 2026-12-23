package com.capgemini.conferir_cartao_fiscal.util;

import com.capgemini.conferir_cartao_fiscal.exception.ApiTemporariamenteIndisponivelException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.function.Supplier;

public final class RetryUtils {

    private static final Logger log =
            LoggerFactory.getLogger(RetryUtils.class);

    private static final int MAX_TENTATIVAS = 3;

    private RetryUtils() {
    }

    public static <T> T executar(
            String operacao,
            Supplier<T> acao) {

        for (int tentativa = 1;
             tentativa <= MAX_TENTATIVAS;
             tentativa++) {

            try {

                return acao.get();

            } catch (ApiTemporariamenteIndisponivelException e) {

                if (tentativa == MAX_TENTATIVAS) {
                    throw e;
                }

                long espera =
                        tentativa == 1 ? 2000 : 4000;

                log.warn(
                        "{} falhou. Tentativa {}/{}. "
                                + "Nova tentativa em {} ms. Motivo: {}",
                        operacao,
                        tentativa,
                        MAX_TENTATIVAS,
                        espera,
                        e.getMessage());

                try {

                    Thread.sleep(espera);

                } catch (InterruptedException ex) {

                    Thread.currentThread().interrupt();

                    throw new IllegalStateException(
                            "Processamento interrompido.",
                            ex);
                }
            }
        }

        throw new IllegalStateException(
                "Falha inesperada na operação: " + operacao);
    }
}