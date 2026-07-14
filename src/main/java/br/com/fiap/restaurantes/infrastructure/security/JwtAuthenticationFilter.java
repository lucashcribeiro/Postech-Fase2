package br.com.fiap.restaurantes.infrastructure.security;

import java.io.IOException;
import java.util.List;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import br.com.fiap.restaurantes.application.port.out.TokenServicePort;
import br.com.fiap.restaurantes.application.port.out.UsuarioAutenticado;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

	private static final String PREFIXO = "Bearer ";

	private final TokenServicePort tokenService;

	public JwtAuthenticationFilter(TokenServicePort tokenService) {
		this.tokenService = tokenService;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		String header = request.getHeader("Authorization");
		if (header != null && header.startsWith(PREFIXO)
				&& SecurityContextHolder.getContext().getAuthentication() == null) {
			try {
				UsuarioAutenticado autenticado = tokenService.extrair(header.substring(PREFIXO.length()));
				List<SimpleGrantedAuthority> authorities = autenticado.papeis().stream()
						.map(SimpleGrantedAuthority::new)
						.toList();
				UsernamePasswordAuthenticationToken authentication =
						new UsernamePasswordAuthenticationToken(autenticado.email(), null, authorities);
				authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
				SecurityContextHolder.getContext().setAuthentication(authentication);
			}
			catch (RuntimeException ex) {
				SecurityContextHolder.clearContext();
			}
		}
		filterChain.doFilter(request, response);
	}
}
