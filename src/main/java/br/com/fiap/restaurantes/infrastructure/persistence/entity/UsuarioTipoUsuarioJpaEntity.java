package br.com.fiap.restaurantes.infrastructure.persistence.entity;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;

@Entity
@Table(name = "usuario_tipo_usuario")
public class UsuarioTipoUsuarioJpaEntity {

	@EmbeddedId
	private UsuarioTipoUsuarioId id = new UsuarioTipoUsuarioId();

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@MapsId("usuarioId")
	@JoinColumn(name = "usuario_id", nullable = false)
	private UsuarioJpaEntity usuario;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@MapsId("tipoUsuarioId")
	@JoinColumn(name = "tipo_usuario_id", nullable = false)
	private TipoUsuarioJpaEntity tipoUsuario;

	public UsuarioTipoUsuarioJpaEntity() {
	}

	public UsuarioTipoUsuarioJpaEntity(UsuarioJpaEntity usuario, TipoUsuarioJpaEntity tipoUsuario) {
		this.usuario = usuario;
		this.tipoUsuario = tipoUsuario;
	}

	public UsuarioTipoUsuarioId getId() {
		return id;
	}

	public void setId(UsuarioTipoUsuarioId id) {
		this.id = id;
	}

	public UsuarioJpaEntity getUsuario() {
		return usuario;
	}

	public void setUsuario(UsuarioJpaEntity usuario) {
		this.usuario = usuario;
	}

	public TipoUsuarioJpaEntity getTipoUsuario() {
		return tipoUsuario;
	}

	public void setTipoUsuario(TipoUsuarioJpaEntity tipoUsuario) {
		this.tipoUsuario = tipoUsuario;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (!(o instanceof UsuarioTipoUsuarioJpaEntity that)) {
			return false;
		}
		if (id == null || id.getUsuarioId() == null || id.getTipoUsuarioId() == null
				|| that.id == null || that.id.getUsuarioId() == null || that.id.getTipoUsuarioId() == null) {
			return false;
		}
		return id.equals(that.id);
	}

	@Override
	public int hashCode() {
		return getClass().hashCode();
	}
}
