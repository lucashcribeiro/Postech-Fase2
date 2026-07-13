package br.com.fiap.restaurantes.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import br.com.fiap.restaurantes.domain.exception.BusinessConflictException;
import br.com.fiap.restaurantes.domain.exception.DomainException;
import br.com.fiap.restaurantes.domain.exception.ResourceNotFoundException;

class DomainModelTest {

	@Test
	void deveAssociarDoisTiposAoMesmoUsuario() {
		Usuario usuario = new Usuario("Lucas", "lucas@email.com");
		TipoUsuario cliente = new TipoUsuario(1L, "Cliente");
		TipoUsuario dono = new TipoUsuario(2L, "Dono de Restaurante");

		usuario.associarTipo(cliente);
		usuario.associarTipo(dono);

		assertEquals(2, usuario.getTipos().size());
	}

	@Test
	void deveRejeitarAssociacaoDuplicada() {
		Usuario usuario = new Usuario("Lucas", "lucas@email.com");
		TipoUsuario cliente = new TipoUsuario(1L, "Cliente");
		usuario.associarTipo(cliente);

		assertThrows(BusinessConflictException.class, () -> usuario.associarTipo(cliente));
	}

	@Test
	void deveRejeitarDesassociacaoInexistente() {
		Usuario usuario = new Usuario("Lucas", "lucas@email.com");
		assertThrows(ResourceNotFoundException.class, () -> usuario.desassociarTipo(99L));
	}

	@Test
	void deveNormalizarEmail() {
		Usuario usuario = new Usuario("Lucas", "  LUCAS@Email.COM ");
		assertEquals("lucas@email.com", usuario.getEmail());
	}

	@Test
	void deveRejeitarPrecoZeroOuNegativo() {
		assertThrows(DomainException.class,
				() -> new ItemCardapio(1L, "Prato", "Desc", BigDecimal.ZERO, false, "/foto.jpg"));
		assertThrows(DomainException.class,
				() -> new ItemCardapio(1L, "Prato", "Desc", new BigDecimal("-1.00"), false, "/foto.jpg"));
	}

	@Test
	void deveCriarItemComPrecoValido() {
		ItemCardapio item = new ItemCardapio(1L, "Lasanha", "Desc", new BigDecimal("49.90"), false, "/foto.jpg");
		assertTrue(item.getPreco().compareTo(BigDecimal.ZERO) > 0);
	}

	@Test
	void deveRejeitarNomeDeTipoVazio() {
		assertThrows(DomainException.class, () -> new TipoUsuario("  "));
	}

	@Test
	void deveRejeitarRestauranteSemDono() {
		assertThrows(DomainException.class,
				() -> new Restaurante("Cantina", "Rua 1", "Italiana", "11h-23h", null));
	}
}
