package br.com.renner.infra.exception;

public class AccountNotFoundException extends RuntimeException {
    public AccountNotFoundException(final Long accountId) {
        super("Account not found with id: " + accountId);
    }
}
