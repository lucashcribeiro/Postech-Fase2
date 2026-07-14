package br.com.fiap.restaurantes.infrastructure.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.TransactionTemplate;

import br.com.fiap.restaurantes.application.port.in.UsuarioUseCase;
import br.com.fiap.restaurantes.application.port.out.PasswordEncoderPort;
import br.com.fiap.restaurantes.application.port.out.UsuarioRepositoryPort;
import br.com.fiap.restaurantes.application.service.UsuarioService;
import br.com.fiap.restaurantes.application.exception.BusinessConflictException;
import br.com.fiap.restaurantes.domain.model.Usuario;

@ExtendWith(MockitoExtension.class)
class TransactionalUseCaseDecoratorTest {

	@Mock
	private PlatformTransactionManager transactionManager;

	@Mock
	private TransactionStatus transactionStatus;

	@Mock
	private UsuarioRepositoryPort usuarioRepository;

	@Mock
	private PasswordEncoderPort passwordEncoder;

	private UsuarioUseCase useCase;

	@BeforeEach
	void setUp() {
		useCase = TransactionalUseCaseDecorator.wrap(UsuarioUseCase.class,
				new UsuarioService(usuarioRepository, passwordEncoder), new TransactionTemplate(transactionManager));
	}

	private void stubTransacao() {
		when(transactionManager.getTransaction(any())).thenReturn(transactionStatus);
	}

	@Test
	void deveExecutarCasoDeUsoMultiPassoEmUmaUnicaTransacaoDeEscrita() {
		stubTransacao();
		when(usuarioRepository.existsById(1L)).thenReturn(true);
		when(usuarioRepository.hasRestaurantes(1L)).thenReturn(false);

		useCase.excluir(1L);

		verify(usuarioRepository).deleteById(1L);
		ArgumentCaptor<TransactionDefinition> definicao = ArgumentCaptor.forClass(TransactionDefinition.class);
		verify(transactionManager, times(1)).getTransaction(definicao.capture());
		verify(transactionManager, times(1)).commit(transactionStatus);
		assertThat(definicao.getValue().isReadOnly()).isFalse();
	}

	@Test
	void deveRetornarResultadoDoCasoDeUsoEConfirmarTransacao() {
		stubTransacao();
		Usuario usuario = new Usuario(1L, "Lucas", "lucas@email.com");
		when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));

		Usuario result = useCase.buscarPorId(1L);

		assertThat(result).isSameAs(usuario);
		verify(transactionManager).commit(transactionStatus);
	}

	@Test
	void devePropagarExcecaoDeNegocioComTipoOriginalEReverterTransacao() {
		stubTransacao();
		when(passwordEncoder.encode("senha123")).thenReturn("hash-bcrypt");
		when(usuarioRepository.existsByEmail("lucas@email.com")).thenReturn(true);

		assertThatThrownBy(() -> useCase.criar("Lucas", "lucas@email.com", "senha123"))
				.isInstanceOf(BusinessConflictException.class)
				.hasMessage("Email já cadastrado");

		verify(transactionManager).rollback(transactionStatus);
		verify(transactionManager, never()).commit(any());
	}

	@Test
	void deveAbrirTransacaoSomenteLeituraNosMetodosDeConsulta() {
		stubTransacao();
		when(usuarioRepository.findAll()).thenReturn(List.of());

		useCase.listar();

		ArgumentCaptor<TransactionDefinition> definicao = ArgumentCaptor.forClass(TransactionDefinition.class);
		verify(transactionManager).getTransaction(definicao.capture());
		assertThat(definicao.getValue().isReadOnly()).isTrue();
	}

	@Test
	void deveManterReflexividadeDeEqualsSemAbrirTransacao() {
		assertThat(useCase.equals(useCase)).isTrue();
		assertThat(useCase.equals(new Object())).isFalse();
		verify(transactionManager, never()).getTransaction(any());
	}

	@Test
	void naoDeveAbrirTransacaoParaToStringEHashCode() {
		assertThat(useCase.toString()).isNotNull();
		assertThat(useCase.hashCode()).isEqualTo(useCase.hashCode());
		verify(transactionManager, never()).getTransaction(any());
	}
}
