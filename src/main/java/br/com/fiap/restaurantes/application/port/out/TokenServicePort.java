package br.com.fiap.restaurantes.application.port.out;

import br.com.fiap.restaurantes.domain.model.Usuario;

public interface TokenServicePort {

	String gerarToken(Usuario usuario);

	UsuarioAutenticado extrair(String token);
}
