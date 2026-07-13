package br.com.fiap.restaurantes.infrastructure.persistence.adapter;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import br.com.fiap.restaurantes.application.port.out.ItemCardapioRepositoryPort;
import br.com.fiap.restaurantes.domain.exception.ResourceNotFoundException;
import br.com.fiap.restaurantes.domain.model.ItemCardapio;
import br.com.fiap.restaurantes.infrastructure.persistence.entity.ItemCardapioJpaEntity;
import br.com.fiap.restaurantes.infrastructure.persistence.mapper.ItemCardapioPersistenceMapper;
import br.com.fiap.restaurantes.infrastructure.persistence.repository.ItemCardapioJpaRepository;

@Component
@Transactional
public class ItemCardapioRepositoryAdapter implements ItemCardapioRepositoryPort {

	private final ItemCardapioJpaRepository itemCardapioJpaRepository;

	public ItemCardapioRepositoryAdapter(ItemCardapioJpaRepository itemCardapioJpaRepository) {
		this.itemCardapioJpaRepository = itemCardapioJpaRepository;
	}

	@Override
	public ItemCardapio save(ItemCardapio item) {
		ItemCardapioJpaEntity entity;
		if (item.getId() == null) {
			entity = ItemCardapioPersistenceMapper.toEntity(item);
		}
		else {
			entity = itemCardapioJpaRepository.findById(item.getId())
					.orElseThrow(() -> new ResourceNotFoundException("Item de cardápio não encontrado"));
			ItemCardapioPersistenceMapper.updateEntity(entity, item);
		}
		return ItemCardapioPersistenceMapper.toDomain(itemCardapioJpaRepository.save(entity));
	}

	@Override
	public Optional<ItemCardapio> findById(Long id) {
		return itemCardapioJpaRepository.findById(id).map(ItemCardapioPersistenceMapper::toDomain);
	}

	@Override
	public List<ItemCardapio> findByRestauranteId(Long restauranteId) {
		return itemCardapioJpaRepository.findByRestauranteId(restauranteId).stream()
				.map(ItemCardapioPersistenceMapper::toDomain)
				.collect(Collectors.toList());
	}

	@Override
	public void deleteById(Long id) {
		itemCardapioJpaRepository.deleteById(id);
	}

	@Override
	public boolean existsById(Long id) {
		return itemCardapioJpaRepository.existsById(id);
	}
}
