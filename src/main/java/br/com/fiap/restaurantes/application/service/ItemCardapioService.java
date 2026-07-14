package br.com.fiap.restaurantes.application.service;

import java.math.BigDecimal;
import java.util.List;

import br.com.fiap.restaurantes.application.port.in.ItemCardapioUseCase;
import br.com.fiap.restaurantes.application.port.out.ItemCardapioRepositoryPort;
import br.com.fiap.restaurantes.application.port.out.RestauranteRepositoryPort;
import br.com.fiap.restaurantes.application.exception.ResourceNotFoundException;
import br.com.fiap.restaurantes.domain.model.ItemCardapio;

public class ItemCardapioService implements ItemCardapioUseCase {

	private final ItemCardapioRepositoryPort itemCardapioRepository;
	private final RestauranteRepositoryPort restauranteRepository;

	public ItemCardapioService(ItemCardapioRepositoryPort itemCardapioRepository,
			RestauranteRepositoryPort restauranteRepository) {
		this.itemCardapioRepository = itemCardapioRepository;
		this.restauranteRepository = restauranteRepository;
	}

	@Override
	public ItemCardapio criar(Long restauranteId, String nome, String descricao, BigDecimal preco,
			boolean apenasConsumoLocal, String caminhoFoto) {
		validarRestaurante(restauranteId);
		ItemCardapio item = new ItemCardapio(restauranteId, nome, descricao, preco, apenasConsumoLocal, caminhoFoto);
		return itemCardapioRepository.save(item);
	}

	@Override
	public List<ItemCardapio> listarPorRestaurante(Long restauranteId) {
		validarRestaurante(restauranteId);
		return itemCardapioRepository.findByRestauranteId(restauranteId);
	}

	@Override
	public ItemCardapio buscarPorId(Long id) {
		return itemCardapioRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Item de cardápio não encontrado"));
	}

	@Override
	public ItemCardapio atualizar(Long id, String nome, String descricao, BigDecimal preco,
			boolean apenasConsumoLocal, String caminhoFoto) {
		ItemCardapio item = buscarPorId(id);
		item.setNome(nome);
		item.setDescricao(descricao);
		item.setPreco(preco);
		item.setApenasConsumoLocal(apenasConsumoLocal);
		item.setCaminhoFoto(caminhoFoto);
		return itemCardapioRepository.save(item);
	}

	@Override
	public void excluir(Long id) {
		if (!itemCardapioRepository.existsById(id)) {
			throw new ResourceNotFoundException("Item de cardápio não encontrado");
		}
		itemCardapioRepository.deleteById(id);
	}

	private void validarRestaurante(Long restauranteId) {
		if (!restauranteRepository.existsById(restauranteId)) {
			throw new ResourceNotFoundException("Restaurante não encontrado");
		}
	}
}
