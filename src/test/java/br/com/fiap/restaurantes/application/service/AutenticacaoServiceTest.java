package br.com.fiap.restaurantes.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import br.com.fiap.restaurantes.application.exception.CredenciaisInvalidasException;
import br.com.fiap.restaurantes.application.port.out.PasswordEncoderPort;
import br.com.fiap.restaurantes.application.port.out.TokenServicePort;
import br.com.fiap.restaurantes.application.port.out.UsuarioRepositoryPort;
import br.com.fiap.restaurantes.domain.model.Usuario;

@ExtendWith(MockitoExtension.class)
class AutenticacaoServiceTest {

	@Mock
	private UsuarioRepositoryPort usuarioRepository;

	@Mock
	private PasswordEncoderPort passwordEncoder;

	@Mock
	private TokenServicePort tokenService;

	private AutenticacaoService autenticacaoService;

	@BeforeEach
	void setUp() {
		autenticacaoService = new AutenticacaoService(usuarioRepository, passwordEncoder, tokenService);
	}

	private Usuario usuarioComHash() {
		return Usuario.reconstituir(1L, "Lucas", "lucas@email.com", "hash-bcrypt", Set.of());
	}

	@Test
	void deveAutenticarEGerarToken() {
		Usuario usuario = usuarioComHash();
		when(usuarioRepository.findByEmail("lucas@email.com")).thenReturn(Optional.of(usuario));
		when(passwordEncoder.matches("senha123", "hash-bcrypt")).thenReturn(true);
		when(tokenService.gerarToken(usuario)).thenReturn("jwt-token");

		String token = autenticacaoService.autenticar("lucas@email.com", "senha123");

		assertEquals("jwt-token", token);
	}

	@Test
	void deveNormalizarEmailAntesDeBuscar() {
		Usuario usuario = usuarioComHash();
		when(usuarioRepository.findByEmail("lucas@email.com")).thenReturn(Optional.of(usuario));
		when(passwordEncoder.matches("senha123", "hash-bcrypt")).thenReturn(true);
		when(tokenService.gerarToken(usuario)).thenReturn("jwt-token");

		String token = autenticacaoService.autenticar("  LUCAS@Email.com ", "senha123");

		assertEquals("jwt-token", token);
		verify(usuarioRepository).findByEmail("lucas@email.com");
	}

	@Test
	void deveRejeitarQuandoEmailNaoExiste() {
		when(usuarioRepository.findByEmail("lucas@email.com")).thenReturn(Optional.empty());

		assertThrows(CredenciaisInvalidasException.class,
				() -> autenticacaoService.autenticar("lucas@email.com", "senha123"));
		verify(tokenService, never()).gerarToken(org.mockito.ArgumentMatchers.any());
	}

	@Test
	void deveRejeitarSenhaIncorreta() {
		Usuario usuario = usuarioComHash();
		when(usuarioRepository.findByEmail("lucas@email.com")).thenReturn(Optional.of(usuario));
		when(passwordEncoder.matches("errada", "hash-bcrypt")).thenReturn(false);

		assertThrows(CredenciaisInvalidasException.class,
				() -> autenticacaoService.autenticar("lucas@email.com", "errada"));
		verify(tokenService, never()).gerarToken(org.mockito.ArgumentMatchers.any());
	}

	@Test
	void deveRejeitarSenhaNula() {
		when(usuarioRepository.findByEmail("lucas@email.com")).thenReturn(Optional.of(usuarioComHash()));

		assertThrows(CredenciaisInvalidasException.class,
				() -> autenticacaoService.autenticar("lucas@email.com", null));
		verify(tokenService, never()).gerarToken(org.mockito.ArgumentMatchers.any());
	}
}
