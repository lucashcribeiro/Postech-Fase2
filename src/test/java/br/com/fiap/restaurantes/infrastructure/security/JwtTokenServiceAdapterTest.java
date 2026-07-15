package br.com.fiap.restaurantes.infrastructure.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Set;

import org.junit.jupiter.api.Test;

import br.com.fiap.restaurantes.application.port.out.UsuarioAutenticado;
import br.com.fiap.restaurantes.domain.model.TipoUsuario;
import br.com.fiap.restaurantes.domain.model.Usuario;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.security.SignatureException;

class JwtTokenServiceAdapterTest {

	private static final String SEGREDO = "0123456789-0123456789-0123456789-abcdef";
	private static final String OUTRO_SEGREDO = "9876543210-9876543210-9876543210-ABCDEF";

	private Usuario usuarioComPapeis() {
		return Usuario.reconstituir(1L, "Lucas", "lucas@email.com", "hash",
				Set.of(new TipoUsuario(1L, "Cliente"), new TipoUsuario(2L, "Dono de Restaurante")));
	}

	@Test
	void deveGerarTokenEExtrairIdentidadeComPapeis() {
		JwtTokenServiceAdapter adapter = new JwtTokenServiceAdapter(SEGREDO, 3_600_000L);

		String token = adapter.gerarToken(usuarioComPapeis());
		assertNotNull(token);

		UsuarioAutenticado autenticado = adapter.extrair(token);
		assertEquals(1L, autenticado.id());
		assertEquals("lucas@email.com", autenticado.email());
		assertEquals(Set.of("Cliente", "Dono de Restaurante"), autenticado.papeis());
	}

	@Test
	void deveRejeitarTokenExpirado() {
		JwtTokenServiceAdapter adapter = new JwtTokenServiceAdapter(SEGREDO, -1_000L);

		String tokenExpirado = adapter.gerarToken(usuarioComPapeis());

		assertThrows(ExpiredJwtException.class, () -> adapter.extrair(tokenExpirado));
	}

	@Test
	void deveRejeitarTokenComAssinaturaDeOutraChave() {
		JwtTokenServiceAdapter emissor = new JwtTokenServiceAdapter(SEGREDO, 3_600_000L);
		JwtTokenServiceAdapter verificador = new JwtTokenServiceAdapter(OUTRO_SEGREDO, 3_600_000L);

		String token = emissor.gerarToken(usuarioComPapeis());

		assertThrows(SignatureException.class, () -> verificador.extrair(token));
	}
}
