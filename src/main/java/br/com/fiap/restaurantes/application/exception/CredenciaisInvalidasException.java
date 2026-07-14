package br.com.fiap.restaurantes.application.exception;

public class CredenciaisInvalidasException extends RuntimeException {

	public CredenciaisInvalidasException(String message) {
		super(message);
	}
}
