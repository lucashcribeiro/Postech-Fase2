package br.com.fiap.restaurantes.infrastructure.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Set;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import br.com.fiap.restaurantes.application.port.out.TokenServicePort;
import br.com.fiap.restaurantes.application.port.out.UsuarioAutenticado;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@ExtendWith(MockitoExtension.class)
class JwtAuthenticationFilterTest {

	@Mock
	private TokenServicePort tokenService;

	@Mock
	private HttpServletRequest request;

	@Mock
	private HttpServletResponse response;

	@Mock
	private FilterChain filterChain;

	private JwtAuthenticationFilter filter;

	@BeforeEach
	void setUp() {
		filter = new JwtAuthenticationFilter(tokenService);
		SecurityContextHolder.clearContext();
	}

	@AfterEach
	void tearDown() {
		SecurityContextHolder.clearContext();
	}

	@Test
	void devePopularContextoComTokenValido() throws Exception {
		when(request.getHeader("Authorization")).thenReturn("Bearer token-valido");
		when(tokenService.extrair("token-valido"))
				.thenReturn(new UsuarioAutenticado(1L, "lucas@email.com", Set.of("Dono de Restaurante")));

		filter.doFilterInternal(request, response, filterChain);

		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		assertEquals("lucas@email.com", auth.getName());
		assertTrue(auth.getAuthorities().contains(new SimpleGrantedAuthority("Dono de Restaurante")));
		verify(filterChain).doFilter(request, response);
	}

	@Test
	void deveSeguirSemAutenticarQuandoNaoHaHeader() throws Exception {
		when(request.getHeader("Authorization")).thenReturn(null);

		filter.doFilterInternal(request, response, filterChain);

		assertNull(SecurityContextHolder.getContext().getAuthentication());
		verify(filterChain).doFilter(request, response);
	}

	@Test
	void deveLimparContextoQuandoTokenInvalido() throws Exception {
		when(request.getHeader("Authorization")).thenReturn("Bearer token-ruim");
		when(tokenService.extrair("token-ruim")).thenThrow(new RuntimeException("token inválido"));

		filter.doFilterInternal(request, response, filterChain);

		assertNull(SecurityContextHolder.getContext().getAuthentication());
		verify(filterChain).doFilter(request, response);
	}
}
