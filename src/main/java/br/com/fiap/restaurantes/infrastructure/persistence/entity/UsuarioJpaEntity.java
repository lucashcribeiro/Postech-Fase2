package br.com.fiap.restaurantes.infrastructure.persistence.entity;

import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "usuario")
public class UsuarioJpaEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, length = 150)
	private String nome;

	@Column(nullable = false, unique = true, length = 200)
	private String email;

	@Column(nullable = false, length = 100)
	private String senha;

	@OneToMany(mappedBy = "usuario", cascade = CascadeType.ALL, orphanRemoval = true)
	private Set<UsuarioTipoUsuarioJpaEntity> tiposAssociados = new HashSet<>();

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
		this.nome = nome;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getSenha() {
		return senha;
	}

	public void setSenha(String senha) {
		this.senha = senha;
	}

	public Set<UsuarioTipoUsuarioJpaEntity> getTiposAssociados() {
		return tiposAssociados;
	}

	public void setTiposAssociados(Set<UsuarioTipoUsuarioJpaEntity> tiposAssociados) {
		this.tiposAssociados = tiposAssociados;
	}

	public void limparTipos() {
		tiposAssociados.clear();
	}

	public void adicionarTipo(TipoUsuarioJpaEntity tipoUsuario) {
		UsuarioTipoUsuarioJpaEntity associacao = new UsuarioTipoUsuarioJpaEntity(this, tipoUsuario);
		tiposAssociados.add(associacao);
	}
}
