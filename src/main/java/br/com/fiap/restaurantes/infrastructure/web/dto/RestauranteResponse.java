package br.com.fiap.restaurantes.infrastructure.web.dto;

public record RestauranteResponse(
		Long id,
		String nome,
		String endereco,
		String tipoCozinha,
		String horarioFuncionamento,
		Long donoUsuarioId
) {
}
