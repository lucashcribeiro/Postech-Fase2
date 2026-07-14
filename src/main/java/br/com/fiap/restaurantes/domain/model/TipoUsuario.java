package br.com.fiap.restaurantes.domain.model;

import java.util.Objects;

import br.com.fiap.restaurantes.domain.exception.DomainException;

public class TipoUsuario {

	private Long id;
	private String nome;

	public TipoUsuario(String nome) {
		setNome(nome);
	}

	public TipoUsuario(Long id, String nome) {
		this(nome);
		this.id = id;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		if (nome == null || nome.isBlank()) {
			throw new DomainException("Nome do tipo de usuário é obrigatório");
		}
		this.nome = nome.trim();
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj) {
			return true;
		}
		if (!(obj instanceof TipoUsuario other)) {
			return false;
		}
		return id != null && Objects.equals(id, other.id);
	}

	@Override
	public int hashCode() {
		return getClass().hashCode();
	}
}
