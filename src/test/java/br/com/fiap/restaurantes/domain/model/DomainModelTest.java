package br.com.fiap.restaurantes.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.Set;

import org.junit.jupiter.api.Test;

import br.com.fiap.restaurantes.domain.exception.DomainException;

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
	void deveIgnorarAssociacaoDuplicada() {
		Usuario usuario = new Usuario("Lucas", "lucas@email.com");
		TipoUsuario cliente = new TipoUsuario(1L, "Cliente");
		usuario.associarTipo(cliente);

		usuario.associarTipo(cliente);

		assertEquals(1, usuario.getTipos().size());
	}

	@Test
	void deveRejeitarDesassociacaoInexistente() {
		Usuario usuario = new Usuario("Lucas", "lucas@email.com");
		assertThrows(DomainException.class, () -> usuario.desassociarTipo(99L));
	}

	@Test
	void deveReconstituirUsuarioComTipos() {
		TipoUsuario cliente = new TipoUsuario(1L, "Cliente");
		TipoUsuario dono = new TipoUsuario(2L, "Dono de Restaurante");

		Usuario usuario = Usuario.reconstituir(10L, "Lucas", "lucas@email.com", "hash-bcrypt", Set.of(cliente, dono));

		assertEquals(10L, usuario.getId());
		assertEquals("lucas@email.com", usuario.getEmail().value());
		assertEquals("hash-bcrypt", usuario.getSenhaHash());
		assertEquals(2, usuario.getTipos().size());
	}

	@Test
	void deveConsiderarTiposComMesmoIdComoIguais() {
		assertEquals(new TipoUsuario(1L, "Cliente"), new TipoUsuario(1L, "Cliente renomeado"));
		assertEquals(new TipoUsuario(1L, "Cliente").hashCode(), new TipoUsuario(1L, "Outro").hashCode());
		assertNotEquals(new TipoUsuario(1L, "Cliente"), new TipoUsuario(2L, "Cliente"));
	}

	@Test
	void deveDiferenciarTiposSemIdPorInstancia() {
		assertNotEquals(new TipoUsuario("Cliente"), new TipoUsuario("Cliente"));
		TipoUsuario semId = new TipoUsuario("Cliente");
		assertEquals(semId, semId);
	}

	@Test
	void deveNormalizarEmail() {
		Usuario usuario = new Usuario("Lucas", "  LUCAS@Email.COM ");
		assertEquals("lucas@email.com", usuario.getEmail().value());
	}

	@Test
	void deveRejeitarEmailComFormatoInvalido() {
		assertThrows(DomainException.class, () -> new Email("sem-arroba"));
		assertThrows(DomainException.class, () -> new Email("a@b"));
		assertThrows(DomainException.class, () -> new Email("  "));
	}

	@Test
	void deveConsiderarEmailsComMesmoValorIguais() {
		assertEquals(new Email("LUCAS@email.com"), new Email("lucas@email.com"));
		assertEquals(new Email("lucas@email.com").hashCode(), new Email("lucas@email.com").hashCode());
	}

	@Test
	void deveExigirSenhaNaoVazia() {
		Usuario usuario = new Usuario("Lucas", "lucas@email.com");
		assertThrows(DomainException.class, () -> usuario.definirSenhaHash("  "));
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
