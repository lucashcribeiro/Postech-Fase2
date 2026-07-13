package br.com.fiap.restaurantes.application.port.in;

import java.util.List;
import java.util.Set;

import br.com.fiap.restaurantes.domain.model.TipoUsuario;

public interface TipoUsuarioUseCase {

	TipoUsuario criar(String nome);

	List<TipoUsuario> listar();

	TipoUsuario buscarPorId(Long id);

	TipoUsuario atualizar(Long id, String nome);

	void excluir(Long id);

	void associarAoUsuario(Long usuarioId, Long tipoId);

	void desassociarDoUsuario(Long usuarioId, Long tipoId);

	Set<TipoUsuario> listarTiposDoUsuario(Long usuarioId);
}
