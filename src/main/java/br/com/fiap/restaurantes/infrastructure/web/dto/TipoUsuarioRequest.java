package br.com.fiap.restaurantes.infrastructure.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TipoUsuarioRequest(
		@NotBlank @Size(max = 100) String nome
) {
}
