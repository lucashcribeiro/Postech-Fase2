package br.com.fiap.restaurantes.infrastructure.web.dto;

import java.util.List;

public record UsuarioResponse(
		Long id,
		String nome,
		String email,
		List<TipoUsuarioResponse> tipos
) {
}
