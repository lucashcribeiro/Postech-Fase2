package br.com.fiap.restaurantes.infrastructure.web.dto;

import java.time.OffsetDateTime;

public record ErrorResponse(
		int status,
		String titulo,
		String detalhe,
		String caminho,
		OffsetDateTime horario
) {
}
