package br.com.fiap.restaurantes.application.port.in;

import java.math.BigDecimal;
import java.util.List;

import br.com.fiap.restaurantes.domain.model.ItemCardapio;

public interface ItemCardapioUseCase {

	ItemCardapio criar(Long restauranteId, String nome, String descricao, BigDecimal preco,
			boolean apenasConsumoLocal, String caminhoFoto);

	@SomenteLeitura
	List<ItemCardapio> listarPorRestaurante(Long restauranteId);

	@SomenteLeitura
	ItemCardapio buscarPorId(Long id);

	ItemCardapio atualizar(Long id, String nome, String descricao, BigDecimal preco, boolean apenasConsumoLocal,
			String caminhoFoto);

	void excluir(Long id);
}
