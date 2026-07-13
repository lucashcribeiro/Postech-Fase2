package br.com.fiap.restaurantes.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.com.fiap.restaurantes.infrastructure.persistence.entity.RestauranteJpaEntity;

public interface RestauranteJpaRepository extends JpaRepository<RestauranteJpaEntity, Long> {

	@Query("select count(i) > 0 from ItemCardapioJpaEntity i where i.restauranteId = :restauranteId")
	boolean hasItens(@Param("restauranteId") Long restauranteId);
}
