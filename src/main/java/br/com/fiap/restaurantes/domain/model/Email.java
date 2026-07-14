package br.com.fiap.restaurantes.domain.model;

import java.util.Objects;
import java.util.regex.Pattern;

import br.com.fiap.restaurantes.domain.exception.DomainException;

public final class Email {

	private static final Pattern FORMATO = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

	private final String valor;

	public Email(String valor) {
		if (valor == null || valor.isBlank()) {
			throw new DomainException("Email do usuário é obrigatório");
		}
		String normalizado = valor.trim().toLowerCase();
		if (!FORMATO.matcher(normalizado).matches()) {
			throw new DomainException("Email inválido");
		}
		this.valor = normalizado;
	}

	public String value() {
		return valor;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (!(o instanceof Email other)) {
			return false;
		}
		return valor.equals(other.valor);
	}

	@Override
	public int hashCode() {
		return Objects.hash(valor);
	}

	@Override
	public String toString() {
		return valor;
	}
}
