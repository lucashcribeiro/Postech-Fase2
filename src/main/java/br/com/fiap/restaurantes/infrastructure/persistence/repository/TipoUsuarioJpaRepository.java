package br.com.fiap.restaurantes.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.com.fiap.restaurantes.infrastructure.persistence.entity.TipoUsuarioJpaEntity;

public interface TipoUsuarioJpaRepository extends JpaRepository<TipoUsuarioJpaEntity, Long> {

	boolean existsByNome(String nome);

	boolean existsByNomeAndIdNot(String nome, Long id);

	@Query(value = """
			select count(*) from usuario_tipo_usuario
			where tipo_usuario_id = :tipoId
			""", nativeQuery = true)
	long countAssociacoes(@Param("tipoId") Long tipoId);
}
