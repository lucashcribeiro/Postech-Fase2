package br.com.fiap.restaurantes.domain.model;

import java.util.Collections;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

import br.com.fiap.restaurantes.domain.exception.BusinessConflictException;
import br.com.fiap.restaurantes.domain.exception.DomainException;
import br.com.fiap.restaurantes.domain.exception.ResourceNotFoundException;

public class Usuario {

	private Long id;
	private String nome;
	private String email;
	private final Set<TipoUsuario> tipos = new HashSet<>();

	public Usuario(String nome, String email) {
		setNome(nome);
		setEmail(email);
	}

	public Usuario(Long id, String nome, String email) {
		this(nome, email);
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
			throw new DomainException("Nome do usuário é obrigatório");
		}
		this.nome = nome.trim();
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		if (email == null || email.isBlank()) {
			throw new DomainException("Email do usuário é obrigatório");
		}
		this.email = email.trim().toLowerCase();
	}

	public Set<TipoUsuario> getTipos() {
		return Collections.unmodifiableSet(tipos);
	}

	public void associarTipo(TipoUsuario tipo) {
		Objects.requireNonNull(tipo, "Tipo de usuário é obrigatório");
		if (tipos.stream().anyMatch(t -> Objects.equals(t.getId(), tipo.getId()))) {
			throw new BusinessConflictException("Tipo já associado ao usuário");
		}
		tipos.add(tipo);
	}

	public void desassociarTipo(Long tipoId) {
		boolean removed = tipos.removeIf(t -> Objects.equals(t.getId(), tipoId));
		if (!removed) {
			throw new ResourceNotFoundException("Tipo não associado ao usuário");
		}
	}

	public void substituirTipos(Set<TipoUsuario> novosTipos) {
		tipos.clear();
		if (novosTipos != null) {
			tipos.addAll(novosTipos);
		}
	}
}
