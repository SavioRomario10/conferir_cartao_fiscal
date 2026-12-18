package com.capgemini.conferir_cartao_fiscal.exception;

public class PlanilhaInvalidaException extends RuntimeException {

    public PlanilhaInvalidaException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}