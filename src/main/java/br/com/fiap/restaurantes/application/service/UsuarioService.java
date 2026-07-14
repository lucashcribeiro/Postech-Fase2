package br.com.fiap.restaurantes.application.service;

import java.util.List;

import br.com.fiap.restaurantes.application.port.in.UsuarioUseCase;
import br.com.fiap.restaurantes.application.port.out.PasswordEncoderPort;
import br.com.fiap.restaurantes.application.port.out.UsuarioRepositoryPort;
import br.com.fiap.restaurantes.application.exception.BusinessConflictException;
import br.com.fiap.restaurantes.application.exception.ResourceNotFoundException;
import br.com.fiap.restaurantes.application.exception.SenhaObrigatoriaException;
import br.com.fiap.restaurantes.domain.model.Usuario;

public class UsuarioService implements UsuarioUseCase {

	private final UsuarioRepositoryPort usuarioRepository;
	private final PasswordEncoderPort passwordEncoder;

	public UsuarioService(UsuarioRepositoryPort usuarioRepository, PasswordEncoderPort passwordEncoder) {
		this.usuarioRepository = usuarioRepository;
		this.passwordEncoder = passwordEncoder;
	}

	@Override
	public Usuario criar(String nome, String email, String senha) {
		if (senha == null || senha.isBlank()) {
			throw new SenhaObrigatoriaException("Senha do usuário é obrigatória");
		}
		Usuario usuario = new Usuario(nome, email);
		usuario.definirSenhaHash(passwordEncoder.encode(senha));
		if (usuarioRepository.existsByEmail(usuario.getEmail().value())) {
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
		if (usuarioRepository.existsByEmailAndIdNot(usuario.getEmail().value(), id)) {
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
