package br.com.fiap.restaurantes.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import br.com.fiap.restaurantes.application.port.out.ItemCardapioRepositoryPort;
import br.com.fiap.restaurantes.application.port.out.PasswordEncoderPort;
import br.com.fiap.restaurantes.application.port.out.RestauranteRepositoryPort;
import br.com.fiap.restaurantes.application.port.out.TipoUsuarioRepositoryPort;
import br.com.fiap.restaurantes.application.port.out.UsuarioRepositoryPort;
import br.com.fiap.restaurantes.application.exception.BusinessConflictException;
import br.com.fiap.restaurantes.application.exception.ResourceNotFoundException;
import br.com.fiap.restaurantes.domain.model.ItemCardapio;
import br.com.fiap.restaurantes.domain.model.Restaurante;
import br.com.fiap.restaurantes.domain.model.TipoUsuario;
import br.com.fiap.restaurantes.domain.model.Usuario;

@ExtendWith(MockitoExtension.class)
class UseCaseCoverageTest {

	@Mock
	private UsuarioRepositoryPort usuarioRepository;

	@Mock
	private TipoUsuarioRepositoryPort tipoUsuarioRepository;

	@Mock
	private RestauranteRepositoryPort restauranteRepository;

	@Mock
	private ItemCardapioRepositoryPort itemCardapioRepository;

	@Mock
	private PasswordEncoderPort passwordEncoder;

	private UsuarioService usuarioService;
	private TipoUsuarioService tipoUsuarioService;
	private RestauranteService restauranteService;
	private ItemCardapioService itemCardapioService;

	@BeforeEach
	void setUp() {
		usuarioService = new UsuarioService(usuarioRepository, passwordEncoder);
		tipoUsuarioService = new TipoUsuarioService(tipoUsuarioRepository, usuarioRepository);
		restauranteService = new RestauranteService(restauranteRepository, usuarioRepository);
		itemCardapioService = new ItemCardapioService(itemCardapioRepository, restauranteRepository);
	}

	@Test
	void deveListarEAtualizarUsuario() {
		Usuario existente = new Usuario(1L, "Lucas", "lucas@email.com");
		when(usuarioRepository.findAll()).thenReturn(List.of(existente));
		when(usuarioRepository.findById(1L)).thenReturn(Optional.of(existente));
		when(usuarioRepository.existsByEmailAndIdNot("novo@email.com", 1L)).thenReturn(false);
		when(usuarioRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

		assertEquals(1, usuarioService.listar().size());
		Usuario atualizado = usuarioService.atualizar(1L, "Lucas A.", "novo@email.com");
		assertEquals("novo@email.com", atualizado.getEmail().value());
	}

	@Test
	void deveExcluirUsuarioSemRestaurantes() {
		when(usuarioRepository.existsById(1L)).thenReturn(true);
		when(usuarioRepository.hasRestaurantes(1L)).thenReturn(false);
		usuarioService.excluir(1L);
		verify(usuarioRepository).deleteById(1L);
	}

	@Test
	void deveGerenciarCrudDeTipoUsuario() {
		when(tipoUsuarioRepository.existsByNome("Cliente VIP")).thenReturn(false);
		when(tipoUsuarioRepository.save(any())).thenAnswer(inv -> {
			TipoUsuario t = inv.getArgument(0);
			t.setId(3L);
			return t;
		});
		TipoUsuario criado = tipoUsuarioService.criar("Cliente VIP");
		assertEquals(3L, criado.getId());

		TipoUsuario existente = new TipoUsuario(3L, "Cliente VIP");
		when(tipoUsuarioRepository.findAll()).thenReturn(List.of(existente));
		when(tipoUsuarioRepository.findById(3L)).thenReturn(Optional.of(existente));
		when(tipoUsuarioRepository.existsByNomeAndIdNot("Cliente Premium", 3L)).thenReturn(false);
		when(tipoUsuarioRepository.existsById(3L)).thenReturn(true);
		when(tipoUsuarioRepository.isAssociadoAAlgumUsuario(3L)).thenReturn(false);

		assertEquals(1, tipoUsuarioService.listar().size());
		assertEquals("Cliente VIP", tipoUsuarioService.buscarPorId(3L).getNome());
		tipoUsuarioService.atualizar(3L, "Cliente Premium");
		tipoUsuarioService.excluir(3L);
		verify(tipoUsuarioRepository).deleteById(3L);
	}

	@Test
	void deveBloquearExclusaoDeTipoAssociado() {
		when(tipoUsuarioRepository.existsById(1L)).thenReturn(true);
		when(tipoUsuarioRepository.isAssociadoAAlgumUsuario(1L)).thenReturn(true);
		assertThrows(BusinessConflictException.class, () -> tipoUsuarioService.excluir(1L));
	}

	@Test
	void deveDesassociarTipoDoUsuario() {
		Usuario usuario = new Usuario(1L, "Lucas", "lucas@email.com");
		usuario.associarTipo(new TipoUsuario(1L, "Cliente"));
		when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
		when(tipoUsuarioRepository.existsById(1L)).thenReturn(true);
		when(usuarioRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

		tipoUsuarioService.desassociarDoUsuario(1L, 1L);
		assertEquals(0, usuario.getTipos().size());
	}

	@Test
	void deveAtualizarEExcluirRestaurante() {
		Restaurante existente = new Restaurante(1L, "Cantina", "Rua 1", "Italiana", "11h-23h", 10L);
		when(restauranteRepository.findById(1L)).thenReturn(Optional.of(existente));
		when(usuarioRepository.existsById(10L)).thenReturn(true);
		when(restauranteRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
		when(restauranteRepository.existsById(1L)).thenReturn(true);
		when(restauranteRepository.hasItens(1L)).thenReturn(false);

		Restaurante atualizado = restauranteService.atualizar(1L, "Cantina 2", "Rua 2", "Japonesa", "12h-22h", 10L);
		assertEquals("Cantina 2", atualizado.getNome());
		restauranteService.excluir(1L);
		verify(restauranteRepository).deleteById(1L);
	}

	@Test
	void deveBloquearExclusaoDeRestauranteComItens() {
		when(restauranteRepository.existsById(1L)).thenReturn(true);
		when(restauranteRepository.hasItens(1L)).thenReturn(true);
		assertThrows(BusinessConflictException.class, () -> restauranteService.excluir(1L));
	}

	@Test
	void deveAtualizarEExcluirItem() {
		ItemCardapio item = new ItemCardapio(5L, 1L, "Prato", "Desc", new BigDecimal("10.00"), false, "/f.jpg");
		when(itemCardapioRepository.findById(5L)).thenReturn(Optional.of(item));
		when(itemCardapioRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
		when(itemCardapioRepository.existsById(5L)).thenReturn(true);
		when(restauranteRepository.existsById(1L)).thenReturn(true);
		when(itemCardapioRepository.findByRestauranteId(1L)).thenReturn(List.of(item));

		assertEquals(1, itemCardapioService.listarPorRestaurante(1L).size());
		ItemCardapio atualizado = itemCardapioService.atualizar(5L, "Prato 2", "Nova", new BigDecimal("12.00"), true,
				"/n.jpg");
		assertEquals("Prato 2", atualizado.getNome());
		itemCardapioService.excluir(5L);
		verify(itemCardapioRepository).deleteById(5L);
	}

	@Test
	void deveFalharAoBuscarItemInexistente() {
		when(itemCardapioRepository.findById(99L)).thenReturn(Optional.empty());
		assertThrows(ResourceNotFoundException.class, () -> itemCardapioService.buscarPorId(99L));
	}

	@Test
	void deveFalharAoCriarTipoDuplicado() {
		when(tipoUsuarioRepository.existsByNome("Cliente")).thenReturn(true);
		assertThrows(BusinessConflictException.class, () -> tipoUsuarioService.criar("Cliente"));
	}

	@Test
	void deveListarRestaurantes() {
		when(restauranteRepository.findAll())
				.thenReturn(List.of(new Restaurante(1L, "A", "B", "C", "D", 1L)));
		assertEquals(1, restauranteService.listar().size());
	}
}
