package com.capgemini.conferir_cartao_fiscal.exception;

public class ApiTemporariamenteIndisponivelException
        extends RuntimeException {

    public ApiTemporariamenteIndisponivelException(
            String mensagem) {

        super(mensagem);
    }

    public ApiTemporariamenteIndisponivelException(
            String mensagem,
            Throwable causa) {

        super(mensagem, causa);
    }
}