package br.com.fiap.restaurantes.infrastructure.web.dto;

import java.math.BigDecimal;

public record ItemCardapioResponse(
		Long id,
		Long restauranteId,
		String nome,
		String descricao,
		BigDecimal preco,
		boolean apenasConsumoLocal,
		String caminhoFoto
) {
}
