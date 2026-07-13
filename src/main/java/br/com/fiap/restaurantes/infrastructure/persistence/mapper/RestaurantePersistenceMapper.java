package br.com.fiap.restaurantes.infrastructure.persistence.mapper;

import br.com.fiap.restaurantes.domain.model.Restaurante;
import br.com.fiap.restaurantes.infrastructure.persistence.entity.RestauranteJpaEntity;

public final class RestaurantePersistenceMapper {

	private RestaurantePersistenceMapper() {
	}

	public static Restaurante toDomain(RestauranteJpaEntity entity) {
		return new Restaurante(
				entity.getId(),
				entity.getNome(),
				entity.getEndereco(),
				entity.getTipoCozinha(),
				entity.getHorarioFuncionamento(),
				entity.getDonoUsuarioId());
	}

	public static RestauranteJpaEntity toEntity(Restaurante restaurante) {
		RestauranteJpaEntity entity = new RestauranteJpaEntity();
		entity.setId(restaurante.getId());
		entity.setNome(restaurante.getNome());
		entity.setEndereco(restaurante.getEndereco());
		entity.setTipoCozinha(restaurante.getTipoCozinha());
		entity.setHorarioFuncionamento(restaurante.getHorarioFuncionamento());
		entity.setDonoUsuarioId(restaurante.getDonoUsuarioId());
		return entity;
	}

	public static void updateEntity(RestauranteJpaEntity entity, Restaurante restaurante) {
		entity.setNome(restaurante.getNome());
		entity.setEndereco(restaurante.getEndereco());
		entity.setTipoCozinha(restaurante.getTipoCozinha());
		entity.setHorarioFuncionamento(restaurante.getHorarioFuncionamento());
		entity.setDonoUsuarioId(restaurante.getDonoUsuarioId());
	}
}
