package br.com.fiap.restaurantes.application.port.in;

import java.util.List;

import br.com.fiap.restaurantes.domain.model.Usuario;

public interface UsuarioUseCase {

	Usuario criar(String nome, String email, String senha);

	@SomenteLeitura
	List<Usuario> listar();

	@SomenteLeitura
	Usuario buscarPorId(Long id);

	Usuario atualizar(Long id, String nome, String email);

	void excluir(Long id);
}
