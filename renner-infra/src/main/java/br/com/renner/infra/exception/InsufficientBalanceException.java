package br.com.renner.infra.exception;

public class InsufficientBalanceException extends IllegalStateException {

    public InsufficientBalanceException() {
        super("Insufficient balance");
    }
}
