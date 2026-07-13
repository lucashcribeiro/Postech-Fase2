package br.com.fiap.restaurantes.infrastructure.persistence.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.com.fiap.restaurantes.infrastructure.persistence.entity.UsuarioJpaEntity;

public interface UsuarioJpaRepository extends JpaRepository<UsuarioJpaEntity, Long> {

	Optional<UsuarioJpaEntity> findByEmail(String email);

	boolean existsByEmail(String email);

	boolean existsByEmailAndIdNot(String email, Long id);

	@Query("select count(r) > 0 from RestauranteJpaEntity r where r.donoUsuarioId = :usuarioId")
	boolean hasRestaurantes(@Param("usuarioId") Long usuarioId);

	@Query("""
			select distinct u from UsuarioJpaEntity u
			left join fetch u.tiposAssociados ta
			left join fetch ta.tipoUsuario
			where u.id = :id
			""")
	Optional<UsuarioJpaEntity> findByIdWithTipos(@Param("id") Long id);

	@Query("""
			select distinct u from UsuarioJpaEntity u
			left join fetch u.tiposAssociados ta
			left join fetch ta.tipoUsuario
			""")
	List<UsuarioJpaEntity> findAllWithTipos();
}
