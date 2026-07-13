package br.com.fiap.restaurantes.infrastructure.persistence.adapter;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import br.com.fiap.restaurantes.application.port.out.TipoUsuarioRepositoryPort;
import br.com.fiap.restaurantes.domain.exception.ResourceNotFoundException;
import br.com.fiap.restaurantes.domain.model.TipoUsuario;
import br.com.fiap.restaurantes.infrastructure.persistence.entity.TipoUsuarioJpaEntity;
import br.com.fiap.restaurantes.infrastructure.persistence.mapper.TipoUsuarioPersistenceMapper;
import br.com.fiap.restaurantes.infrastructure.persistence.repository.TipoUsuarioJpaRepository;

@Component
@Transactional
public class TipoUsuarioRepositoryAdapter implements TipoUsuarioRepositoryPort {

	private final TipoUsuarioJpaRepository tipoUsuarioJpaRepository;

	public TipoUsuarioRepositoryAdapter(TipoUsuarioJpaRepository tipoUsuarioJpaRepository) {
		this.tipoUsuarioJpaRepository = tipoUsuarioJpaRepository;
	}

	@Override
	public TipoUsuario save(TipoUsuario tipoUsuario) {
		TipoUsuarioJpaEntity entity;
		if (tipoUsuario.getId() == null) {
			entity = TipoUsuarioPersistenceMapper.toEntity(tipoUsuario);
		}
		else {
			entity = tipoUsuarioJpaRepository.findById(tipoUsuario.getId())
					.orElseThrow(() -> new ResourceNotFoundException("Tipo de usuário não encontrado"));
			entity.setNome(tipoUsuario.getNome());
		}
		return TipoUsuarioPersistenceMapper.toDomain(tipoUsuarioJpaRepository.save(entity));
	}

	@Override
	public Optional<TipoUsuario> findById(Long id) {
		return tipoUsuarioJpaRepository.findById(id).map(TipoUsuarioPersistenceMapper::toDomain);
	}

	@Override
	public List<TipoUsuario> findAll() {
		return tipoUsuarioJpaRepository.findAll().stream()
				.map(TipoUsuarioPersistenceMapper::toDomain)
				.collect(Collectors.toList());
	}

	@Override
	public void deleteById(Long id) {
		tipoUsuarioJpaRepository.deleteById(id);
	}

	@Override
	public boolean existsById(Long id) {
		return tipoUsuarioJpaRepository.existsById(id);
	}

	@Override
	public boolean existsByNome(String nome) {
		return tipoUsuarioJpaRepository.existsByNome(nome);
	}

	@Override
	public boolean existsByNomeAndIdNot(String nome, Long id) {
		return tipoUsuarioJpaRepository.existsByNomeAndIdNot(nome, id);
	}

	@Override
	public boolean isAssociadoAAlgumUsuario(Long tipoId) {
		return tipoUsuarioJpaRepository.countAssociacoes(tipoId) > 0;
	}
}
