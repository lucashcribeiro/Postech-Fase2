package br.com.fiap.restaurantes.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import br.com.fiap.restaurantes.application.port.out.ItemCardapioRepositoryPort;
import br.com.fiap.restaurantes.application.port.out.PasswordEncoderPort;
import br.com.fiap.restaurantes.application.port.out.RestauranteRepositoryPort;
import br.com.fiap.restaurantes.application.port.out.UsuarioRepositoryPort;
import br.com.fiap.restaurantes.application.exception.BusinessConflictException;
import br.com.fiap.restaurantes.application.exception.ResourceNotFoundException;
import br.com.fiap.restaurantes.application.exception.SenhaObrigatoriaException;
import br.com.fiap.restaurantes.domain.model.ItemCardapio;
import br.com.fiap.restaurantes.domain.model.Restaurante;
import br.com.fiap.restaurantes.domain.model.Usuario;

@ExtendWith(MockitoExtension.class)
class ApplicationServiceTest {

	@Mock
	private UsuarioRepositoryPort usuarioRepository;

	@Mock
	private RestauranteRepositoryPort restauranteRepository;

	@Mock
	private ItemCardapioRepositoryPort itemCardapioRepository;

	@Mock
	private PasswordEncoderPort passwordEncoder;

	private UsuarioService usuarioService;
	private RestauranteService restauranteService;
	private ItemCardapioService itemCardapioService;

	@BeforeEach
	void setUp() {
		usuarioService = new UsuarioService(usuarioRepository, passwordEncoder);
		restauranteService = new RestauranteService(restauranteRepository, usuarioRepository);
		itemCardapioService = new ItemCardapioService(itemCardapioRepository, restauranteRepository);
	}

	@Test
	void deveCriarUsuario() {
		when(passwordEncoder.encode("senha123")).thenReturn("hash-bcrypt");
		when(usuarioRepository.existsByEmail("lucas@email.com")).thenReturn(false);
		when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> {
			Usuario u = inv.getArgument(0);
			u.setId(1L);
			return u;
		});

		Usuario criado = usuarioService.criar("Lucas", "lucas@email.com", "senha123");

		assertEquals(1L, criado.getId());
		assertEquals("lucas@email.com", criado.getEmail().value());
		assertEquals("hash-bcrypt", criado.getSenhaHash());
	}

	@Test
	void deveRejeitarSenhaEmBranco() {
		assertThrows(SenhaObrigatoriaException.class,
				() -> usuarioService.criar("Lucas", "lucas@email.com", " "));
		assertThrows(SenhaObrigatoriaException.class,
				() -> usuarioService.criar("Lucas", "lucas@email.com", null));
	}

	@Test
	void deveRejeitarEmailDuplicado() {
		when(passwordEncoder.encode("senha123")).thenReturn("hash-bcrypt");
		when(usuarioRepository.existsByEmail("lucas@email.com")).thenReturn(true);
		assertThrows(BusinessConflictException.class,
				() -> usuarioService.criar("Lucas", "lucas@email.com", "senha123"));
	}

	@Test
	void deveCriarRestauranteComDonoExistente() {
		when(usuarioRepository.existsById(1L)).thenReturn(true);
		when(restauranteRepository.save(any(Restaurante.class))).thenAnswer(inv -> {
			Restaurante r = inv.getArgument(0);
			r.setId(10L);
			return r;
		});

		Restaurante restaurante = restauranteService.criar("Cantina", "Rua 1", "Italiana", "11h-23h", 1L);

		assertEquals(10L, restaurante.getId());
		assertEquals(1L, restaurante.getDonoUsuarioId());
	}

	@Test
	void deveRejeitarDonoInexistente() {
		when(usuarioRepository.existsById(99L)).thenReturn(false);
		assertThrows(ResourceNotFoundException.class,
				() -> restauranteService.criar("Cantina", "Rua 1", "Italiana", "11h-23h", 99L));
	}

	@Test
	void deveBloquearExclusaoDeUsuarioComRestaurante() {
		when(usuarioRepository.existsById(1L)).thenReturn(true);
		when(usuarioRepository.hasRestaurantes(1L)).thenReturn(true);
		assertThrows(BusinessConflictException.class, () -> usuarioService.excluir(1L));
	}

	@Test
	void deveCriarItemDeCardapio() {
		when(restauranteRepository.existsById(1L)).thenReturn(true);
		when(itemCardapioRepository.save(any(ItemCardapio.class))).thenAnswer(inv -> {
			ItemCardapio item = inv.getArgument(0);
			item.setId(5L);
			return item;
		});

		ItemCardapio item = itemCardapioService.criar(1L, "Lasanha", "Desc", new BigDecimal("49.90"), false,
				"/foto.jpg");

		assertEquals(5L, item.getId());
		verify(itemCardapioRepository).save(any(ItemCardapio.class));
	}

	@Test
	void deveRejeitarItemComRestauranteInexistente() {
		when(restauranteRepository.existsById(99L)).thenReturn(false);
		assertThrows(ResourceNotFoundException.class, () -> itemCardapioService.criar(99L, "Lasanha", "Desc",
				new BigDecimal("49.90"), false, "/foto.jpg"));
	}

	@Test
	void deveBuscarUsuarioInexistente() {
		when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());
		assertThrows(ResourceNotFoundException.class, () -> usuarioService.buscarPorId(99L));
	}
}
