package br.com.fiap.restaurantes.application.port.in;

public interface AutenticacaoUseCase {

	@SomenteLeitura
	String autenticar(String email, String senha);
}
