package br.com.fiap.restaurantes.application.port.out;

import java.util.List;
import java.util.Optional;

import br.com.fiap.restaurantes.domain.model.Usuario;

public interface UsuarioRepositoryPort {

	Usuario save(Usuario usuario);

	Optional<Usuario> findById(Long id);

	Optional<Usuario> findByEmail(String email);

	List<Usuario> findAll();

	void deleteById(Long id);

	boolean existsById(Long id);

	boolean existsByEmail(String email);

	boolean existsByEmailAndIdNot(String email, Long id);

	boolean hasRestaurantes(Long usuarioId);
}
