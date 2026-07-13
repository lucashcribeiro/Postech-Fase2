package br.com.fiap.restaurantes.infrastructure.persistence.adapter;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import br.com.fiap.restaurantes.application.port.out.RestauranteRepositoryPort;
import br.com.fiap.restaurantes.domain.exception.ResourceNotFoundException;
import br.com.fiap.restaurantes.domain.model.Restaurante;
import br.com.fiap.restaurantes.infrastructure.persistence.entity.RestauranteJpaEntity;
import br.com.fiap.restaurantes.infrastructure.persistence.mapper.RestaurantePersistenceMapper;
import br.com.fiap.restaurantes.infrastructure.persistence.repository.RestauranteJpaRepository;

@Component
@Transactional
public class RestauranteRepositoryAdapter implements RestauranteRepositoryPort {

	private final RestauranteJpaRepository restauranteJpaRepository;

	public RestauranteRepositoryAdapter(RestauranteJpaRepository restauranteJpaRepository) {
		this.restauranteJpaRepository = restauranteJpaRepository;
	}

	@Override
	public Restaurante save(Restaurante restaurante) {
		RestauranteJpaEntity entity;
		if (restaurante.getId() == null) {
			entity = RestaurantePersistenceMapper.toEntity(restaurante);
		}
		else {
			entity = restauranteJpaRepository.findById(restaurante.getId())
					.orElseThrow(() -> new ResourceNotFoundException("Restaurante não encontrado"));
			RestaurantePersistenceMapper.updateEntity(entity, restaurante);
		}
		return RestaurantePersistenceMapper.toDomain(restauranteJpaRepository.save(entity));
	}

	@Override
	public Optional<Restaurante> findById(Long id) {
		return restauranteJpaRepository.findById(id).map(RestaurantePersistenceMapper::toDomain);
	}

	@Override
	public List<Restaurante> findAll() {
		return restauranteJpaRepository.findAll().stream()
				.map(RestaurantePersistenceMapper::toDomain)
				.collect(Collectors.toList());
	}

	@Override
	public void deleteById(Long id) {
		restauranteJpaRepository.deleteById(id);
	}

	@Override
	public boolean existsById(Long id) {
		return restauranteJpaRepository.existsById(id);
	}

	@Override
	public boolean hasItens(Long restauranteId) {
		return restauranteJpaRepository.hasItens(restauranteId);
	}
}
