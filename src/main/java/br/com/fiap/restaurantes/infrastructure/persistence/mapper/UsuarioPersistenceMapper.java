package br.com.fiap.restaurantes.infrastructure.persistence.mapper;

import java.util.stream.Collectors;

import br.com.fiap.restaurantes.domain.model.Usuario;
import br.com.fiap.restaurantes.infrastructure.persistence.entity.UsuarioJpaEntity;
import br.com.fiap.restaurantes.infrastructure.persistence.entity.UsuarioTipoUsuarioJpaEntity;

public final class UsuarioPersistenceMapper {

	private UsuarioPersistenceMapper() {
	}

	public static Usuario toDomain(UsuarioJpaEntity entity) {
		return Usuario.reconstituir(entity.getId(), entity.getNome(), entity.getEmail(), entity.getSenha(),
				entity.getTiposAssociados().stream()
						.map(UsuarioTipoUsuarioJpaEntity::getTipoUsuario)
						.map(TipoUsuarioPersistenceMapper::toDomain)
						.collect(Collectors.toSet()));
	}

	public static UsuarioJpaEntity toEntity(Usuario usuario) {
		UsuarioJpaEntity entity = new UsuarioJpaEntity();
		entity.setId(usuario.getId());
		entity.setNome(usuario.getNome());
		entity.setEmail(usuario.getEmail().value());
		entity.setSenha(usuario.getSenhaHash());
		return entity;
	}

	public static void updateEntity(UsuarioJpaEntity entity, Usuario usuario) {
		entity.setNome(usuario.getNome());
		entity.setEmail(usuario.getEmail().value());
	}
}
