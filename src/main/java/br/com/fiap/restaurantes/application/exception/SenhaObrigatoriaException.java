package br.com.fiap.restaurantes.application.exception;

public class SenhaObrigatoriaException extends RuntimeException {

	public SenhaObrigatoriaException(String message) {
		super(message);
	}
}
