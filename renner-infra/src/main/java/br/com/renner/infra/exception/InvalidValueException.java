package br.com.renner.infra.exception;

public class InvalidValueException extends IllegalArgumentException {

    public InvalidValueException() {
        super("Value cannot be less than zero");
    }
}
