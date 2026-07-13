package br.com.fiap.restaurantes.infrastructure.web.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ItemCardapioRequest(
		@NotBlank @Size(max = 150) String nome,
		@NotBlank @Size(max = 500) String descricao,
		@NotNull @DecimalMin(value = "0.01", inclusive = true) BigDecimal preco,
		@NotNull Boolean apenasConsumoLocal,
		@NotBlank @Size(max = 500) String caminhoFoto
) {
}
