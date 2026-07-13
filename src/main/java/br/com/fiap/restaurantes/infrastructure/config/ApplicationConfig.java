package br.com.fiap.restaurantes.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import br.com.fiap.restaurantes.application.port.in.ItemCardapioUseCase;
import br.com.fiap.restaurantes.application.port.in.RestauranteUseCase;
import br.com.fiap.restaurantes.application.port.in.TipoUsuarioUseCase;
import br.com.fiap.restaurantes.application.port.in.UsuarioUseCase;
import br.com.fiap.restaurantes.application.port.out.ItemCardapioRepositoryPort;
import br.com.fiap.restaurantes.application.port.out.RestauranteRepositoryPort;
import br.com.fiap.restaurantes.application.port.out.TipoUsuarioRepositoryPort;
import br.com.fiap.restaurantes.application.port.out.UsuarioRepositoryPort;
import br.com.fiap.restaurantes.application.service.ItemCardapioService;
import br.com.fiap.restaurantes.application.service.RestauranteService;
import br.com.fiap.restaurantes.application.service.TipoUsuarioService;
import br.com.fiap.restaurantes.application.service.UsuarioService;

@Configuration
public class ApplicationConfig {

	@Bean
	UsuarioUseCase usuarioUseCase(UsuarioRepositoryPort usuarioRepositoryPort) {
		return new UsuarioService(usuarioRepositoryPort);
	}

	@Bean
	TipoUsuarioUseCase tipoUsuarioUseCase(TipoUsuarioRepositoryPort tipoUsuarioRepositoryPort,
			UsuarioRepositoryPort usuarioRepositoryPort) {
		return new TipoUsuarioService(tipoUsuarioRepositoryPort, usuarioRepositoryPort);
	}

	@Bean
	RestauranteUseCase restauranteUseCase(RestauranteRepositoryPort restauranteRepositoryPort,
			UsuarioRepositoryPort usuarioRepositoryPort) {
		return new RestauranteService(restauranteRepositoryPort, usuarioRepositoryPort);
	}

	@Bean
	ItemCardapioUseCase itemCardapioUseCase(ItemCardapioRepositoryPort itemCardapioRepositoryPort,
			RestauranteRepositoryPort restauranteRepositoryPort) {
		return new ItemCardapioService(itemCardapioRepositoryPort, restauranteRepositoryPort);
	}
}
