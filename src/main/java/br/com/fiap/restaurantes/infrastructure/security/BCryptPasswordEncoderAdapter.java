package br.com.fiap.restaurantes.infrastructure.security;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import br.com.fiap.restaurantes.application.port.out.PasswordEncoderPort;

@Component
public class BCryptPasswordEncoderAdapter implements PasswordEncoderPort {

	private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

	@Override
	public String encode(String senhaEmTextoPuro) {
		return encoder.encode(senhaEmTextoPuro);
	}

	@Override
	public boolean matches(String senhaEmTextoPuro, String senhaHash) {
		if (senhaHash == null) {
			return false;
		}
		return encoder.matches(senhaEmTextoPuro, senhaHash);
	}
}
