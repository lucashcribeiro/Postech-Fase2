package br.com.fiap.restaurantes.infrastructure.persistence.entity;

import java.io.Serializable;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class UsuarioTipoUsuarioId implements Serializable {

	@Column(name = "usuario_id")
	private Long usuarioId;

	@Column(name = "tipo_usuario_id")
	private Long tipoUsuarioId;

	public UsuarioTipoUsuarioId() {
	}

	public UsuarioTipoUsuarioId(Long usuarioId, Long tipoUsuarioId) {
		this.usuarioId = usuarioId;
		this.tipoUsuarioId = tipoUsuarioId;
	}

	public Long getUsuarioId() {
		return usuarioId;
	}

	public void setUsuarioId(Long usuarioId) {
		this.usuarioId = usuarioId;
	}

	public Long getTipoUsuarioId() {
		return tipoUsuarioId;
	}

	public void setTipoUsuarioId(Long tipoUsuarioId) {
		this.tipoUsuarioId = tipoUsuarioId;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (!(o instanceof UsuarioTipoUsuarioId that)) {
			return false;
		}
		return Objects.equals(usuarioId, that.usuarioId)
				&& Objects.equals(tipoUsuarioId, that.tipoUsuarioId);
	}

	@Override
	public int hashCode() {
		return Objects.hash(usuarioId, tipoUsuarioId);
	}
}
