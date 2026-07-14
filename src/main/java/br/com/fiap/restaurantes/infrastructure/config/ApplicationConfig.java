package br.com.fiap.restaurantes.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.support.TransactionTemplate;

import br.com.fiap.restaurantes.application.port.in.AutenticacaoUseCase;
import br.com.fiap.restaurantes.application.port.in.ItemCardapioUseCase;
import br.com.fiap.restaurantes.application.port.in.RestauranteUseCase;
import br.com.fiap.restaurantes.application.port.in.TipoUsuarioUseCase;
import br.com.fiap.restaurantes.application.port.in.UsuarioUseCase;
import br.com.fiap.restaurantes.application.port.out.ItemCardapioRepositoryPort;
import br.com.fiap.restaurantes.application.port.out.PasswordEncoderPort;
import br.com.fiap.restaurantes.application.port.out.RestauranteRepositoryPort;
import br.com.fiap.restaurantes.application.port.out.TipoUsuarioRepositoryPort;
import br.com.fiap.restaurantes.application.port.out.TokenServicePort;
import br.com.fiap.restaurantes.application.port.out.UsuarioRepositoryPort;
import br.com.fiap.restaurantes.application.service.AutenticacaoService;
import br.com.fiap.restaurantes.application.service.ItemCardapioService;
import br.com.fiap.restaurantes.application.service.RestauranteService;
import br.com.fiap.restaurantes.application.service.TipoUsuarioService;
import br.com.fiap.restaurantes.application.service.UsuarioService;

@Configuration
public class ApplicationConfig {

	@Bean
	UsuarioUseCase usuarioUseCase(UsuarioRepositoryPort usuarioRepositoryPort,
			PasswordEncoderPort passwordEncoderPort, TransactionTemplate transactionTemplate) {
		return TransactionalUseCaseDecorator.wrap(UsuarioUseCase.class,
				new UsuarioService(usuarioRepositoryPort, passwordEncoderPort), transactionTemplate);
	}

	@Bean
	AutenticacaoUseCase autenticacaoUseCase(UsuarioRepositoryPort usuarioRepositoryPort,
			PasswordEncoderPort passwordEncoderPort, TokenServicePort tokenServicePort,
			TransactionTemplate transactionTemplate) {
		return TransactionalUseCaseDecorator.wrap(AutenticacaoUseCase.class,
				new AutenticacaoService(usuarioRepositoryPort, passwordEncoderPort, tokenServicePort),
				transactionTemplate);
	}

	@Bean
	TipoUsuarioUseCase tipoUsuarioUseCase(TipoUsuarioRepositoryPort tipoUsuarioRepositoryPort,
			UsuarioRepositoryPort usuarioRepositoryPort, TransactionTemplate transactionTemplate) {
		return TransactionalUseCaseDecorator.wrap(TipoUsuarioUseCase.class,
				new TipoUsuarioService(tipoUsuarioRepositoryPort, usuarioRepositoryPort), transactionTemplate);
	}

	@Bean
	RestauranteUseCase restauranteUseCase(RestauranteRepositoryPort restauranteRepositoryPort,
			UsuarioRepositoryPort usuarioRepositoryPort, TransactionTemplate transactionTemplate) {
		return TransactionalUseCaseDecorator.wrap(RestauranteUseCase.class,
				new RestauranteService(restauranteRepositoryPort, usuarioRepositoryPort), transactionTemplate);
	}

	@Bean
	ItemCardapioUseCase itemCardapioUseCase(ItemCardapioRepositoryPort itemCardapioRepositoryPort,
			RestauranteRepositoryPort restauranteRepositoryPort, TransactionTemplate transactionTemplate) {
		return TransactionalUseCaseDecorator.wrap(ItemCardapioUseCase.class,
				new ItemCardapioService(itemCardapioRepositoryPort, restauranteRepositoryPort), transactionTemplate);
	}
}
