package br.com.fiap.restaurantes.infrastructure.security;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import br.com.fiap.restaurantes.application.port.out.TokenServicePort;
import br.com.fiap.restaurantes.application.port.out.UsuarioAutenticado;
import br.com.fiap.restaurantes.domain.model.TipoUsuario;
import br.com.fiap.restaurantes.domain.model.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtTokenServiceAdapter implements TokenServicePort {

	private final SecretKey chave;
	private final long expiracaoMs;

	public JwtTokenServiceAdapter(
			@Value("${jwt.secret}") String segredo,
			@Value("${jwt.expiration-ms}") long expiracaoMs) {
		this.chave = Keys.hmacShaKeyFor(segredo.getBytes(StandardCharsets.UTF_8));
		this.expiracaoMs = expiracaoMs;
	}

	@Override
	public String gerarToken(Usuario usuario) {
		List<String> papeis = usuario.getTipos().stream()
				.map(TipoUsuario::getNome)
				.collect(Collectors.toList());
		Date agora = new Date();
		Date expiracao = new Date(agora.getTime() + expiracaoMs);
		return Jwts.builder()
				.subject(String.valueOf(usuario.getId()))
				.claim("email", usuario.getEmail().value())
				.claim("papeis", papeis)
				.issuedAt(agora)
				.expiration(expiracao)
				.signWith(chave)
				.compact();
	}

	@Override
	@SuppressWarnings("unchecked")
	public UsuarioAutenticado extrair(String token) {
		Claims claims = Jwts.parser()
				.verifyWith(chave)
				.build()
				.parseSignedClaims(token)
				.getPayload();
		Long id = Long.valueOf(claims.getSubject());
		String email = claims.get("email", String.class);
		List<String> papeis = claims.get("papeis", List.class);
		Set<String> papeisSet = papeis == null ? Set.of() : Set.copyOf(papeis);
		return new UsuarioAutenticado(id, email, papeisSet);
	}
}
