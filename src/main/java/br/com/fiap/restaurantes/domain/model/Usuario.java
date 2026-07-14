package br.com.fiap.restaurantes.domain.model;

import java.util.Collections;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

import br.com.fiap.restaurantes.domain.exception.DomainException;

public class Usuario {

	private Long id;
	private String nome;
	private Email email;
	private String senhaHash;
	private final Set<TipoUsuario> tipos = new HashSet<>();

	public Usuario(String nome, String email) {
		setNome(nome);
		setEmail(email);
	}

	public Usuario(Long id, String nome, String email) {
		this(nome, email);
		this.id = id;
	}

	public static Usuario reconstituir(Long id, String nome, String email, String senhaHash, Set<TipoUsuario> tipos) {
		Usuario usuario = new Usuario(id, nome, email);
		usuario.senhaHash = senhaHash;
		Objects.requireNonNull(tipos, "Tipos do usuário são obrigatórios").forEach(usuario::associarTipo);
		return usuario;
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

	public Email getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = new Email(email);
	}

	public String getSenhaHash() {
		return senhaHash;
	}

	public void definirSenhaHash(String senhaHash) {
		if (senhaHash == null || senhaHash.isBlank()) {
			throw new DomainException("Senha do usuário é obrigatória");
		}
		this.senhaHash = senhaHash;
	}

	public Set<TipoUsuario> getTipos() {
		return Collections.unmodifiableSet(tipos);
	}

	public void associarTipo(TipoUsuario tipo) {
		Objects.requireNonNull(tipo, "Tipo de usuário é obrigatório");
		if (tipos.stream().anyMatch(t -> Objects.equals(t.getId(), tipo.getId()))) {
			return;
		}
		tipos.add(tipo);
	}

	public void desassociarTipo(Long tipoId) {
		boolean removed = tipos.removeIf(t -> Objects.equals(t.getId(), tipoId));
		if (!removed) {
			throw new DomainException("Tipo não associado ao usuário");
		}
	}
}
