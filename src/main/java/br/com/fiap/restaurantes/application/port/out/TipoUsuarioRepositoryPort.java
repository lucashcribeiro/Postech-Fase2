package br.com.fiap.restaurantes.application.port.out;

import java.util.List;
import java.util.Optional;

import br.com.fiap.restaurantes.domain.model.TipoUsuario;

public interface TipoUsuarioRepositoryPort {

	TipoUsuario save(TipoUsuario tipoUsuario);

	Optional<TipoUsuario> findById(Long id);

	List<TipoUsuario> findAll();

	void deleteById(Long id);

	boolean existsById(Long id);

	boolean existsByNome(String nome);

	boolean existsByNomeAndIdNot(String nome, Long id);

	boolean isAssociadoAAlgumUsuario(Long tipoId);
}
