package br.com.fiap.restaurantes.application.port.out;

import java.util.List;
import java.util.Optional;

import br.com.fiap.restaurantes.domain.model.Restaurante;

public interface RestauranteRepositoryPort {

	Restaurante save(Restaurante restaurante);

	Optional<Restaurante> findById(Long id);

	List<Restaurante> findAll();

	void deleteById(Long id);

	boolean existsById(Long id);

	boolean hasItens(Long restauranteId);
}
