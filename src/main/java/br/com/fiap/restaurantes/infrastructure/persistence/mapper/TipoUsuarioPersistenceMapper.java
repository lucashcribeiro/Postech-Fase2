package br.com.fiap.restaurantes.infrastructure.persistence.mapper;

import br.com.fiap.restaurantes.domain.model.TipoUsuario;
import br.com.fiap.restaurantes.infrastructure.persistence.entity.TipoUsuarioJpaEntity;

public final class TipoUsuarioPersistenceMapper {

	private TipoUsuarioPersistenceMapper() {
	}

	public static TipoUsuario toDomain(TipoUsuarioJpaEntity entity) {
		return new TipoUsuario(entity.getId(), entity.getNome());
	}

	public static TipoUsuarioJpaEntity toEntity(TipoUsuario tipo) {
		TipoUsuarioJpaEntity entity = new TipoUsuarioJpaEntity();
		entity.setId(tipo.getId());
		entity.setNome(tipo.getNome());
		return entity;
	}
}
