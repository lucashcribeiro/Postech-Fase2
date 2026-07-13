package br.com.fiap.restaurantes.infrastructure.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import io.swagger.v3.oas.models.OpenAPI;

class OpenApiConfigTest {

	@Test
	void deveExporMetadadosDaApi() {
		OpenAPI openApi = new OpenApiConfig().gestaoRestaurantesOpenApi();

		assertThat(openApi.getInfo().getTitle()).isEqualTo("Gestão de Restaurantes API");
		assertThat(openApi.getInfo().getVersion()).isEqualTo("v1");
		assertThat(openApi.getInfo().getDescription()).contains("Tech Challenge");
	}
}
