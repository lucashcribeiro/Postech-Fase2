package br.com.fiap.restaurantes.infrastructure.web.dto;

public record TokenResponse(
		String token,
		String tipo
) {
}
