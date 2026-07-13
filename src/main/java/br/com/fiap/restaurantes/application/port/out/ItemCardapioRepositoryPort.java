package br.com.fiap.restaurantes.application.port.out;

import java.util.List;
import java.util.Optional;

import br.com.fiap.restaurantes.domain.model.ItemCardapio;

public interface ItemCardapioRepositoryPort {

	ItemCardapio save(ItemCardapio item);

	Optional<ItemCardapio> findById(Long id);

	List<ItemCardapio> findByRestauranteId(Long restauranteId);

	void deleteById(Long id);

	boolean existsById(Long id);
}
