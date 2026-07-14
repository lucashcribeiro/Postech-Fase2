package br.com.fiap.restaurantes.application.port.out;

public interface PasswordEncoderPort {

	String encode(String senhaEmTextoPuro);

	boolean matches(String senhaEmTextoPuro, String senhaHash);
}
