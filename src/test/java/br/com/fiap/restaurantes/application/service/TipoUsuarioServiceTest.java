package br.com.fiap.restaurantes.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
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

import br.com.fiap.restaurantes.application.port.out.TipoUsuarioRepositoryPort;
import br.com.fiap.restaurantes.application.port.out.UsuarioRepositoryPort;
import br.com.fiap.restaurantes.domain.exception.BusinessConflictException;
import br.com.fiap.restaurantes.domain.exception.ResourceNotFoundException;
import br.com.fiap.restaurantes.domain.model.TipoUsuario;
import br.com.fiap.restaurantes.domain.model.Usuario;

@ExtendWith(MockitoExtension.class)
class TipoUsuarioServiceTest {

	@Mock
	private TipoUsuarioRepositoryPort tipoUsuarioRepository;

	@Mock
	private UsuarioRepositoryPort usuarioRepository;

	private TipoUsuarioService service;

	@BeforeEach
	void setUp() {
		service = new TipoUsuarioService(tipoUsuarioRepository, usuarioRepository);
	}

	@Test
	void deveAssociarClienteEDonoAoMesmoUsuario() {
		Usuario usuario = new Usuario(1L, "Lucas", "lucas@email.com");
		TipoUsuario cliente = new TipoUsuario(1L, "Cliente");
		TipoUsuario dono = new TipoUsuario(2L, "Dono de Restaurante");

		when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
		when(tipoUsuarioRepository.findById(1L)).thenReturn(Optional.of(cliente));
		when(tipoUsuarioRepository.findById(2L)).thenReturn(Optional.of(dono));
		when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

		service.associarAoUsuario(1L, 1L);
		service.associarAoUsuario(1L, 2L);

		assertEquals(2, usuario.getTipos().size());
	}

	@Test
	void deveRejeitarAssociacaoDuplicada() {
		Usuario usuario = new Usuario(1L, "Lucas", "lucas@email.com");
		TipoUsuario cliente = new TipoUsuario(1L, "Cliente");
		usuario.associarTipo(cliente);

		when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
		when(tipoUsuarioRepository.findById(1L)).thenReturn(Optional.of(cliente));

		assertThrows(BusinessConflictException.class, () -> service.associarAoUsuario(1L, 1L));
		verify(usuarioRepository, never()).save(any());
	}

	@Test
	void deveListarTiposDoUsuario() {
		Usuario usuario = new Usuario(1L, "Lucas", "lucas@email.com");
		usuario.associarTipo(new TipoUsuario(1L, "Cliente"));
		when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));

		Set<TipoUsuario> tipos = service.listarTiposDoUsuario(1L);

		assertEquals(1, tipos.size());
	}

	@Test
	void deveFalharAoAssociarUsuarioInexistente() {
		when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());
		assertThrows(ResourceNotFoundException.class, () -> service.associarAoUsuario(99L, 1L));
	}
}
