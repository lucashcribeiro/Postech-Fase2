package br.com.fiap.restaurantes.application.service;

import java.util.List;

import br.com.fiap.restaurantes.application.port.in.UsuarioUseCase;
import br.com.fiap.restaurantes.application.port.out.UsuarioRepositoryPort;
import br.com.fiap.restaurantes.domain.exception.BusinessConflictException;
import br.com.fiap.restaurantes.domain.exception.ResourceNotFoundException;
import br.com.fiap.restaurantes.domain.model.Usuario;

public class UsuarioService implements UsuarioUseCase {

	private final UsuarioRepositoryPort usuarioRepository;

	public UsuarioService(UsuarioRepositoryPort usuarioRepository) {
		this.usuarioRepository = usuarioRepository;
	}

	@Override
	public Usuario criar(String nome, String email) {
		Usuario usuario = new Usuario(nome, email);
		if (usuarioRepository.existsByEmail(usuario.getEmail())) {
			throw new BusinessConflictException("Email já cadastrado");
		}
		return usuarioRepository.save(usuario);
	}

	@Override
	public List<Usuario> listar() {
		return usuarioRepository.findAll();
	}

	@Override
	public Usuario buscarPorId(Long id) {
		return usuarioRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado"));
	}

	@Override
	public Usuario atualizar(Long id, String nome, String email) {
		Usuario usuario = buscarPorId(id);
		usuario.setNome(nome);
		usuario.setEmail(email);
		if (usuarioRepository.existsByEmailAndIdNot(usuario.getEmail(), id)) {
			throw new BusinessConflictException("Email já cadastrado");
		}
		return usuarioRepository.save(usuario);
	}

	@Override
	public void excluir(Long id) {
		if (!usuarioRepository.existsById(id)) {
			throw new ResourceNotFoundException("Usuário não encontrado");
		}
		if (usuarioRepository.hasRestaurantes(id)) {
			throw new BusinessConflictException("Usuário possui restaurantes vinculados");
		}
		usuarioRepository.deleteById(id);
	}
}
