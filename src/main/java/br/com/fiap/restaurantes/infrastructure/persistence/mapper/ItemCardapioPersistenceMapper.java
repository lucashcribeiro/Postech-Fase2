package br.com.fiap.restaurantes.infrastructure.persistence.mapper;

import br.com.fiap.restaurantes.domain.model.ItemCardapio;
import br.com.fiap.restaurantes.infrastructure.persistence.entity.ItemCardapioJpaEntity;

public final class ItemCardapioPersistenceMapper {

	private ItemCardapioPersistenceMapper() {
	}

	public static ItemCardapio toDomain(ItemCardapioJpaEntity entity) {
		return new ItemCardapio(
				entity.getId(),
				entity.getRestauranteId(),
				entity.getNome(),
				entity.getDescricao(),
				entity.getPreco(),
				entity.isApenasConsumoLocal(),
				entity.getCaminhoFoto());
	}

	public static ItemCardapioJpaEntity toEntity(ItemCardapio item) {
		ItemCardapioJpaEntity entity = new ItemCardapioJpaEntity();
		entity.setId(item.getId());
		entity.setRestauranteId(item.getRestauranteId());
		entity.setNome(item.getNome());
		entity.setDescricao(item.getDescricao());
		entity.setPreco(item.getPreco());
		entity.setApenasConsumoLocal(item.isApenasConsumoLocal());
		entity.setCaminhoFoto(item.getCaminhoFoto());
		return entity;
	}

	public static void updateEntity(ItemCardapioJpaEntity entity, ItemCardapio item) {
		entity.setNome(item.getNome());
		entity.setDescricao(item.getDescricao());
		entity.setPreco(item.getPreco());
		entity.setApenasConsumoLocal(item.isApenasConsumoLocal());
		entity.setCaminhoFoto(item.getCaminhoFoto());
	}
}
