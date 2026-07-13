package br.com.fiap.restaurantes.infrastructure.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RestauranteRequest(
		@NotBlank @Size(max = 150) String nome,
		@NotBlank @Size(max = 300) String endereco,
		@NotBlank @Size(max = 100) String tipoCozinha,
		@NotBlank @Size(max = 200) String horarioFuncionamento,
		@NotNull Long donoUsuarioId
) {
}
