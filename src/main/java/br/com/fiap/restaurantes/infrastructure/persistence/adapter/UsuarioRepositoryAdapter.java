package br.com.fiap.restaurantes.infrastructure.persistence.adapter;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import br.com.fiap.restaurantes.application.port.out.UsuarioRepositoryPort;
import br.com.fiap.restaurantes.domain.exception.ResourceNotFoundException;
import br.com.fiap.restaurantes.domain.model.Usuario;
import br.com.fiap.restaurantes.infrastructure.persistence.entity.TipoUsuarioJpaEntity;
import br.com.fiap.restaurantes.infrastructure.persistence.entity.UsuarioJpaEntity;
import br.com.fiap.restaurantes.infrastructure.persistence.mapper.UsuarioPersistenceMapper;
import br.com.fiap.restaurantes.infrastructure.persistence.repository.TipoUsuarioJpaRepository;
import br.com.fiap.restaurantes.infrastructure.persistence.repository.UsuarioJpaRepository;

@Component
@Transactional
public class UsuarioRepositoryAdapter implements UsuarioRepositoryPort {

	private final UsuarioJpaRepository usuarioJpaRepository;
	private final TipoUsuarioJpaRepository tipoUsuarioJpaRepository;

	public UsuarioRepositoryAdapter(UsuarioJpaRepository usuarioJpaRepository,
			TipoUsuarioJpaRepository tipoUsuarioJpaRepository) {
		this.usuarioJpaRepository = usuarioJpaRepository;
		this.tipoUsuarioJpaRepository = tipoUsuarioJpaRepository;
	}

	@Override
	public Usuario save(Usuario usuario) {
		final UsuarioJpaEntity entity;
		if (usuario.getId() == null) {
			UsuarioJpaEntity created = UsuarioPersistenceMapper.toEntity(usuario);
			created = usuarioJpaRepository.save(created);
			sincronizarTipos(created, usuario);
			entity = usuarioJpaRepository.save(created);
		}
		else {
			UsuarioJpaEntity existing = usuarioJpaRepository.findByIdWithTipos(usuario.getId())
					.orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado"));
			UsuarioPersistenceMapper.updateEntity(existing, usuario);
			sincronizarTipos(existing, usuario);
			entity = usuarioJpaRepository.save(existing);
		}

		return usuarioJpaRepository.findByIdWithTipos(entity.getId())
				.map(UsuarioPersistenceMapper::toDomain)
				.orElseGet(() -> UsuarioPersistenceMapper.toDomain(entity));
	}

	private void sincronizarTipos(UsuarioJpaEntity entity, Usuario usuario) {
		Set<Long> desejados = usuario.getTipos().stream()
				.map(tipo -> tipo.getId())
				.filter(Objects::nonNull)
				.collect(Collectors.toSet());

		entity.getTiposAssociados().removeIf(associacao ->
				!desejados.contains(associacao.getTipoUsuario().getId()));

		Set<Long> atuais = entity.getTiposAssociados().stream()
				.map(associacao -> associacao.getTipoUsuario().getId())
				.collect(Collectors.toCollection(HashSet::new));

		for (Long tipoId : desejados) {
			if (!atuais.contains(tipoId)) {
				TipoUsuarioJpaEntity tipo = tipoUsuarioJpaRepository.findById(tipoId)
						.orElseThrow(() -> new ResourceNotFoundException("Tipo de usuário não encontrado"));
				entity.adicionarTipo(tipo);
			}
		}
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<Usuario> findById(Long id) {
		return usuarioJpaRepository.findByIdWithTipos(id).map(UsuarioPersistenceMapper::toDomain);
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<Usuario> findByEmail(String email) {
		return usuarioJpaRepository.findByEmail(email).map(UsuarioPersistenceMapper::toDomain);
	}

	@Override
	@Transactional(readOnly = true)
	public List<Usuario> findAll() {
		return usuarioJpaRepository.findAllWithTipos().stream()
				.map(UsuarioPersistenceMapper::toDomain)
				.collect(Collectors.toList());
	}

	@Override
	public void deleteById(Long id) {
		UsuarioJpaEntity entity = usuarioJpaRepository.findByIdWithTipos(id)
				.orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado"));
		entity.limparTipos();
		usuarioJpaRepository.save(entity);
		usuarioJpaRepository.delete(entity);
	}

	@Override
	@Transactional(readOnly = true)
	public boolean existsById(Long id) {
		return usuarioJpaRepository.existsById(id);
	}

	@Override
	@Transactional(readOnly = true)
	public boolean existsByEmail(String email) {
		return usuarioJpaRepository.existsByEmail(email);
	}

	@Override
	@Transactional(readOnly = true)
	public boolean existsByEmailAndIdNot(String email, Long id) {
		return usuarioJpaRepository.existsByEmailAndIdNot(email, id);
	}

	@Override
	@Transactional(readOnly = true)
	public boolean hasRestaurantes(Long usuarioId) {
		return usuarioJpaRepository.hasRestaurantes(usuarioId);
	}
}
