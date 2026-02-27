package br.com.renner.infra.exception;

public class ClientNotFoundException extends RuntimeException {

    public ClientNotFoundException(final Long clientId) {
        super("Client not found with id: " + clientId);
    }

}
