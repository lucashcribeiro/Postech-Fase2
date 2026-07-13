package br.com.fiap.restaurantes.domain.exception;

public class ResourceNotFoundException extends DomainException {

	public ResourceNotFoundException(String message) {
		super(message);
	}
}
