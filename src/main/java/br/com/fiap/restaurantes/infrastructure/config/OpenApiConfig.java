package br.com.fiap.restaurantes.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class OpenApiConfig {

	@Bean
	OpenAPI gestaoRestaurantesOpenApi() {
		return new OpenAPI().info(new Info()
				.title("Gestão de Restaurantes API")
				.description("API compartilhada de gestão de restaurantes — Tech Challenge FIAP Fase 2. "
						+ "CRUDs de usuários, tipos de usuário, restaurantes e itens de cardápio.")
				.version("v1"));
	}
}
