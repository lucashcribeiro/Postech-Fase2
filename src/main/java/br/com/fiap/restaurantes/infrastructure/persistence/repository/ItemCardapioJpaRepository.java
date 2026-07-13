package br.com.fiap.restaurantes.infrastructure.persistence.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.fiap.restaurantes.infrastructure.persistence.entity.ItemCardapioJpaEntity;

public interface ItemCardapioJpaRepository extends JpaRepository<ItemCardapioJpaEntity, Long> {

	List<ItemCardapioJpaEntity> findByRestauranteId(Long restauranteId);
}
