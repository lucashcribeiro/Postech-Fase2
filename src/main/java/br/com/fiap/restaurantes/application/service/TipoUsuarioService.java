package br.com.fiap.restaurantes.application.service;

import java.util.List;
import java.util.Set;

import br.com.fiap.restaurantes.application.port.in.TipoUsuarioUseCase;
import br.com.fiap.restaurantes.application.port.out.TipoUsuarioRepositoryPort;
import br.com.fiap.restaurantes.application.port.out.UsuarioRepositoryPort;
import br.com.fiap.restaurantes.application.exception.BusinessConflictException;
import br.com.fiap.restaurantes.application.exception.ResourceNotFoundException;
import br.com.fiap.restaurantes.domain.model.TipoUsuario;
import br.com.fiap.restaurantes.domain.model.Usuario;

public class TipoUsuarioService implements TipoUsuarioUseCase {

	private final TipoUsuarioRepositoryPort tipoUsuarioRepository;
	private final UsuarioRepositoryPort usuarioRepository;

	public TipoUsuarioService(TipoUsuarioRepositoryPort tipoUsuarioRepository,
			UsuarioRepositoryPort usuarioRepository) {
		this.tipoUsuarioRepository = tipoUsuarioRepository;
		this.usuarioRepository = usuarioRepository;
	}

	@Override
	public TipoUsuario criar(String nome) {
		TipoUsuario tipo = new TipoUsuario(nome);
		if (tipoUsuarioRepository.existsByNome(tipo.getNome())) {
			throw new BusinessConflictException("Tipo de usuário já cadastrado");
		}
		return tipoUsuarioRepository.save(tipo);
	}

	@Override
	public List<TipoUsuario> listar() {
		return tipoUsuarioRepository.findAll();
	}

	@Override
	public TipoUsuario buscarPorId(Long id) {
		return tipoUsuarioRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Tipo de usuário não encontrado"));
	}

	@Override
	public TipoUsuario atualizar(Long id, String nome) {
		TipoUsuario tipo = buscarPorId(id);
		tipo.setNome(nome);
		if (tipoUsuarioRepository.existsByNomeAndIdNot(tipo.getNome(), id)) {
			throw new BusinessConflictException("Tipo de usuário já cadastrado");
		}
		return tipoUsuarioRepository.save(tipo);
	}

	@Override
	public void excluir(Long id) {
		if (!tipoUsuarioRepository.existsById(id)) {
			throw new ResourceNotFoundException("Tipo de usuário não encontrado");
		}
		if (tipoUsuarioRepository.isAssociadoAAlgumUsuario(id)) {
			throw new BusinessConflictException("Tipo de usuário está associado a usuários");
		}
		tipoUsuarioRepository.deleteById(id);
	}

	@Override
	public void associarAoUsuario(Long usuarioId, Long tipoId) {
		Usuario usuario = usuarioRepository.findById(usuarioId)
				.orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado"));
		TipoUsuario tipo = buscarPorId(tipoId);
		usuario.associarTipo(tipo);
		usuarioRepository.save(usuario);
	}

	@Override
	public void desassociarDoUsuario(Long usuarioId, Long tipoId) {
		Usuario usuario = usuarioRepository.findById(usuarioId)
				.orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado"));
		if (!tipoUsuarioRepository.existsById(tipoId)) {
			throw new ResourceNotFoundException("Tipo de usuário não encontrado");
		}
		usuario.desassociarTipo(tipoId);
		usuarioRepository.save(usuario);
	}

	@Override
	public Set<TipoUsuario> listarTiposDoUsuario(Long usuarioId) {
		Usuario usuario = usuarioRepository.findById(usuarioId)
				.orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado"));
		return usuario.getTipos();
	}
}
