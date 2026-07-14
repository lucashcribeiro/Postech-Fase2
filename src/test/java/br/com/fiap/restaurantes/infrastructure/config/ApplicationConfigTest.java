package br.com.fiap.restaurantes.infrastructure.config;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.TransactionTemplate;

import br.com.fiap.restaurantes.application.port.out.ItemCardapioRepositoryPort;
import br.com.fiap.restaurantes.application.port.out.PasswordEncoderPort;
import br.com.fiap.restaurantes.application.port.out.RestauranteRepositoryPort;
import br.com.fiap.restaurantes.application.port.out.TipoUsuarioRepositoryPort;
import br.com.fiap.restaurantes.application.port.out.UsuarioRepositoryPort;

@ExtendWith(MockitoExtension.class)
class ApplicationConfigTest {

	@Mock
	private PlatformTransactionManager transactionManager;

	@Mock
	private TransactionStatus transactionStatus;

	@Mock
	private UsuarioRepositoryPort usuarioRepositoryPort;

	@Mock
	private TipoUsuarioRepositoryPort tipoUsuarioRepositoryPort;

	@Mock
	private RestauranteRepositoryPort restauranteRepositoryPort;

	@Mock
	private ItemCardapioRepositoryPort itemCardapioRepositoryPort;

	@Mock
	private PasswordEncoderPort passwordEncoderPort;

	private final ApplicationConfig config = new ApplicationConfig();

	@Test
	void todoBeanDeCasoDeUsoDeveExecutarDentroDeTransacao() {
		when(transactionManager.getTransaction(any())).thenReturn(transactionStatus);
		TransactionTemplate transactionTemplate = new TransactionTemplate(transactionManager);
		when(usuarioRepositoryPort.findAll()).thenReturn(List.of());
		when(tipoUsuarioRepositoryPort.findAll()).thenReturn(List.of());
		when(restauranteRepositoryPort.findAll()).thenReturn(List.of());
		when(restauranteRepositoryPort.existsById(1L)).thenReturn(true);
		when(itemCardapioRepositoryPort.findByRestauranteId(1L)).thenReturn(List.of());

		config.usuarioUseCase(usuarioRepositoryPort, passwordEncoderPort, transactionTemplate).listar();
		config.tipoUsuarioUseCase(tipoUsuarioRepositoryPort, usuarioRepositoryPort, transactionTemplate).listar();
		config.restauranteUseCase(restauranteRepositoryPort, usuarioRepositoryPort, transactionTemplate).listar();
		config.itemCardapioUseCase(itemCardapioRepositoryPort, restauranteRepositoryPort, transactionTemplate)
				.listarPorRestaurante(1L);

		verify(transactionManager, times(4)).getTransaction(any());
		verify(transactionManager, times(4)).commit(transactionStatus);
	}
}
