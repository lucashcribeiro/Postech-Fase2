package br.com.fiap.restaurantes.infrastructure.web.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UsuarioCreateRequest(
		@NotBlank @Size(max = 150) String nome,
		@NotBlank @Email @Size(max = 200) String email,
		@NotBlank @Size(min = 6, max = 72) String senha
) {
}
