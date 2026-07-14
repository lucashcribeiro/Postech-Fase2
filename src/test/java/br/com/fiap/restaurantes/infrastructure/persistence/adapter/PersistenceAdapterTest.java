package br.com.fiap.restaurantes.infrastructure.persistence.adapter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import br.com.fiap.restaurantes.application.exception.ResourceNotFoundException;
import br.com.fiap.restaurantes.domain.model.ItemCardapio;
import br.com.fiap.restaurantes.domain.model.Restaurante;
import br.com.fiap.restaurantes.domain.model.TipoUsuario;
import br.com.fiap.restaurantes.domain.model.Usuario;
import br.com.fiap.restaurantes.infrastructure.persistence.entity.ItemCardapioJpaEntity;
import br.com.fiap.restaurantes.infrastructure.persistence.entity.RestauranteJpaEntity;
import br.com.fiap.restaurantes.infrastructure.persistence.entity.TipoUsuarioJpaEntity;
import br.com.fiap.restaurantes.infrastructure.persistence.entity.UsuarioJpaEntity;
import br.com.fiap.restaurantes.infrastructure.persistence.repository.ItemCardapioJpaRepository;
import br.com.fiap.restaurantes.infrastructure.persistence.repository.RestauranteJpaRepository;
import br.com.fiap.restaurantes.infrastructure.persistence.repository.TipoUsuarioJpaRepository;
import br.com.fiap.restaurantes.infrastructure.persistence.repository.UsuarioJpaRepository;

@ExtendWith(MockitoExtension.class)
class PersistenceAdapterTest {

	@Mock
	private UsuarioJpaRepository usuarioJpaRepository;

	@Mock
	private TipoUsuarioJpaRepository tipoUsuarioJpaRepository;

	@Mock
	private RestauranteJpaRepository restauranteJpaRepository;

	@Mock
	private ItemCardapioJpaRepository itemCardapioJpaRepository;

	private UsuarioRepositoryAdapter usuarioAdapter;
	private TipoUsuarioRepositoryAdapter tipoAdapter;
	private RestauranteRepositoryAdapter restauranteAdapter;
	private ItemCardapioRepositoryAdapter itemAdapter;

	@BeforeEach
	void setUp() {
		usuarioAdapter = new UsuarioRepositoryAdapter(usuarioJpaRepository, tipoUsuarioJpaRepository);
		tipoAdapter = new TipoUsuarioRepositoryAdapter(tipoUsuarioJpaRepository);
		restauranteAdapter = new RestauranteRepositoryAdapter(restauranteJpaRepository);
		itemAdapter = new ItemCardapioRepositoryAdapter(itemCardapioJpaRepository);
	}

	@Test
	void deveSalvarUsuarioComTipos() {
		TipoUsuarioJpaEntity tipoEntity = new TipoUsuarioJpaEntity();
		tipoEntity.setId(1L);
		tipoEntity.setNome("Cliente");

		UsuarioJpaEntity saved = new UsuarioJpaEntity();
		saved.setId(10L);
		saved.setNome("Lucas");
		saved.setEmail("lucas@email.com");
		saved.adicionarTipo(tipoEntity);

		when(tipoUsuarioJpaRepository.findById(1L)).thenReturn(Optional.of(tipoEntity));
		when(usuarioJpaRepository.save(any())).thenAnswer(inv -> {
			UsuarioJpaEntity entity = inv.getArgument(0);
			entity.setId(10L);
			return entity;
		});
		when(usuarioJpaRepository.findByIdWithTipos(10L)).thenReturn(Optional.of(saved));

		Usuario usuario = new Usuario("Lucas", "lucas@email.com");
		usuario.associarTipo(new TipoUsuario(1L, "Cliente"));

		Usuario result = usuarioAdapter.save(usuario);

		assertThat(result.getId()).isEqualTo(10L);
		assertThat(result.getTipos()).hasSize(1);
	}

	@Test
	void deveAtualizarUsuarioExistente() {
		UsuarioJpaEntity existing = new UsuarioJpaEntity();
		existing.setId(10L);
		existing.setNome("Lucas");
		existing.setEmail("lucas@email.com");

		when(usuarioJpaRepository.findByIdWithTipos(10L)).thenReturn(Optional.of(existing));
		when(usuarioJpaRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

		Usuario usuario = new Usuario(10L, "Lucas Atualizado", "lucas@email.com");
		Usuario result = usuarioAdapter.save(usuario);

		assertThat(result.getNome()).isEqualTo("Lucas Atualizado");
	}

	@Test
	void deveFalharAoAtualizarUsuarioInexistente() {
		when(usuarioJpaRepository.findByIdWithTipos(99L)).thenReturn(Optional.empty());

		Usuario usuario = new Usuario(99L, "Ghost", "ghost@email.com");

		assertThatThrownBy(() -> usuarioAdapter.save(usuario))
				.isInstanceOf(ResourceNotFoundException.class)
				.hasMessageContaining("Usuário não encontrado");
	}

	@Test
	void deveFalharAoAssociarTipoInexistente() {
		UsuarioJpaEntity existing = new UsuarioJpaEntity();
		existing.setId(10L);
		existing.setNome("Lucas");
		existing.setEmail("lucas@email.com");

		when(usuarioJpaRepository.findByIdWithTipos(10L)).thenReturn(Optional.of(existing));
		when(tipoUsuarioJpaRepository.findById(99L)).thenReturn(Optional.empty());

		Usuario usuario = new Usuario(10L, "Lucas", "lucas@email.com");
		usuario.associarTipo(new TipoUsuario(99L, "Inexistente"));

		assertThatThrownBy(() -> usuarioAdapter.save(usuario))
				.isInstanceOf(ResourceNotFoundException.class)
				.hasMessageContaining("Tipo de usuário não encontrado");
	}

	@Test
	void deveConsultarFlagsDeUsuario() {
		UsuarioJpaEntity existing = new UsuarioJpaEntity();
		existing.setId(1L);
		existing.setNome("Lucas");
		existing.setEmail("lucas@email.com");

		when(usuarioJpaRepository.existsById(1L)).thenReturn(true);
		when(usuarioJpaRepository.existsByEmail("a@a.com")).thenReturn(true);
		when(usuarioJpaRepository.existsByEmailAndIdNot("a@a.com", 2L)).thenReturn(false);
		when(usuarioJpaRepository.hasRestaurantes(1L)).thenReturn(true);
		when(usuarioJpaRepository.findByIdWithTipos(1L)).thenReturn(Optional.of(existing));
		when(usuarioJpaRepository.findByEmail("a@a.com")).thenReturn(Optional.empty());
		when(usuarioJpaRepository.findAllWithTipos()).thenReturn(List.of());
		when(usuarioJpaRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

		assertThat(usuarioAdapter.existsById(1L)).isTrue();
		assertThat(usuarioAdapter.existsByEmail("a@a.com")).isTrue();
		assertThat(usuarioAdapter.existsByEmailAndIdNot("a@a.com", 2L)).isFalse();
		assertThat(usuarioAdapter.hasRestaurantes(1L)).isTrue();
		assertThat(usuarioAdapter.findById(1L)).isPresent();
		assertThat(usuarioAdapter.findByEmail("a@a.com")).isEmpty();
		assertThat(usuarioAdapter.findAll()).isEmpty();

		usuarioAdapter.deleteById(1L);
		verify(usuarioJpaRepository).save(existing);
		verify(usuarioJpaRepository).delete(existing);
	}

	@Test
	void deveSalvarEConsultarTipoUsuario() {
		TipoUsuarioJpaEntity entity = new TipoUsuarioJpaEntity();
		entity.setId(1L);
		entity.setNome("Cliente");
		when(tipoUsuarioJpaRepository.save(any())).thenReturn(entity);
		when(tipoUsuarioJpaRepository.findById(1L)).thenReturn(Optional.of(entity));
		when(tipoUsuarioJpaRepository.findAll()).thenReturn(List.of(entity));
		when(tipoUsuarioJpaRepository.existsById(1L)).thenReturn(true);
		when(tipoUsuarioJpaRepository.existsByNome("Cliente")).thenReturn(true);
		when(tipoUsuarioJpaRepository.existsByNomeAndIdNot("Cliente", 2L)).thenReturn(true);
		when(tipoUsuarioJpaRepository.countAssociacoes(1L)).thenReturn(2L);

		TipoUsuario saved = tipoAdapter.save(new TipoUsuario("Cliente"));
		assertThat(saved.getId()).isEqualTo(1L);
		assertThat(tipoAdapter.findById(1L)).isPresent();
		assertThat(tipoAdapter.findAll()).hasSize(1);
		assertThat(tipoAdapter.existsById(1L)).isTrue();
		assertThat(tipoAdapter.existsByNome("Cliente")).isTrue();
		assertThat(tipoAdapter.existsByNomeAndIdNot("Cliente", 2L)).isTrue();
		assertThat(tipoAdapter.isAssociadoAAlgumUsuario(1L)).isTrue();
		tipoAdapter.deleteById(1L);
		verify(tipoUsuarioJpaRepository).deleteById(1L);
	}

	@Test
	void deveAtualizarTipoUsuarioExistente() {
		TipoUsuarioJpaEntity entity = new TipoUsuarioJpaEntity();
		entity.setId(1L);
		entity.setNome("Cliente");
		when(tipoUsuarioJpaRepository.findById(1L)).thenReturn(Optional.of(entity));
		when(tipoUsuarioJpaRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

		TipoUsuario result = tipoAdapter.save(new TipoUsuario(1L, "Cliente VIP"));
		assertThat(result.getNome()).isEqualTo("Cliente VIP");
	}

	@Test
	void deveFalharAoAtualizarTipoUsuarioInexistente() {
		when(tipoUsuarioJpaRepository.findById(99L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> tipoAdapter.save(new TipoUsuario(99L, "Fantasma")))
				.isInstanceOf(ResourceNotFoundException.class)
				.hasMessageContaining("Tipo de usuário não encontrado");
	}

	@Test
	void deveSalvarEConsultarRestaurante() {
		RestauranteJpaEntity entity = new RestauranteJpaEntity();
		entity.setId(1L);
		entity.setNome("Cantina");
		entity.setEndereco("Rua 1");
		entity.setTipoCozinha("Italiana");
		entity.setHorarioFuncionamento("11h-23h");
		entity.setDonoUsuarioId(10L);

		when(restauranteJpaRepository.save(any())).thenReturn(entity);
		when(restauranteJpaRepository.findById(1L)).thenReturn(Optional.of(entity));
		when(restauranteJpaRepository.findAll()).thenReturn(List.of(entity));
		when(restauranteJpaRepository.existsById(1L)).thenReturn(true);
		when(restauranteJpaRepository.hasItens(1L)).thenReturn(false);

		Restaurante saved = restauranteAdapter.save(new Restaurante("Cantina", "Rua 1", "Italiana", "11h-23h", 10L));
		assertThat(saved.getId()).isEqualTo(1L);
		assertThat(restauranteAdapter.findById(1L)).isPresent();
		assertThat(restauranteAdapter.findAll()).hasSize(1);
		assertThat(restauranteAdapter.existsById(1L)).isTrue();
		assertThat(restauranteAdapter.hasItens(1L)).isFalse();
		restauranteAdapter.deleteById(1L);
		verify(restauranteJpaRepository).deleteById(1L);
	}

	@Test
	void deveAtualizarRestauranteExistente() {
		RestauranteJpaEntity entity = new RestauranteJpaEntity();
		entity.setId(1L);
		entity.setNome("Old");
		entity.setEndereco("Rua 1");
		entity.setTipoCozinha("Italiana");
		entity.setHorarioFuncionamento("11h-23h");
		entity.setDonoUsuarioId(10L);
		when(restauranteJpaRepository.findById(1L)).thenReturn(Optional.of(entity));
		when(restauranteJpaRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

		Restaurante result = restauranteAdapter
				.save(new Restaurante(1L, "New", "Rua 2", "Japonesa", "12h-22h", 10L));
		assertThat(result.getNome()).isEqualTo("New");
	}

	@Test
	void deveFalharAoAtualizarRestauranteInexistente() {
		when(restauranteJpaRepository.findById(99L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> restauranteAdapter
				.save(new Restaurante(99L, "Fantasma", "Rua X", "Italiana", "11h-23h", 10L)))
				.isInstanceOf(ResourceNotFoundException.class)
				.hasMessageContaining("Restaurante não encontrado");
	}

	@Test
	void deveSalvarEConsultarItem() {
		ItemCardapioJpaEntity entity = new ItemCardapioJpaEntity();
		entity.setId(5L);
		entity.setRestauranteId(1L);
		entity.setNome("Lasanha");
		entity.setDescricao("Desc");
		entity.setPreco(new BigDecimal("49.90"));
		entity.setApenasConsumoLocal(false);
		entity.setCaminhoFoto("/foto.jpg");

		when(itemCardapioJpaRepository.save(any())).thenReturn(entity);
		when(itemCardapioJpaRepository.findById(5L)).thenReturn(Optional.of(entity));
		when(itemCardapioJpaRepository.findByRestauranteId(1L)).thenReturn(List.of(entity));
		when(itemCardapioJpaRepository.existsById(5L)).thenReturn(true);

		ItemCardapio saved = itemAdapter
				.save(new ItemCardapio(1L, "Lasanha", "Desc", new BigDecimal("49.90"), false, "/foto.jpg"));
		assertThat(saved.getId()).isEqualTo(5L);
		assertThat(itemAdapter.findById(5L)).isPresent();
		assertThat(itemAdapter.findByRestauranteId(1L)).hasSize(1);
		assertThat(itemAdapter.existsById(5L)).isTrue();
		itemAdapter.deleteById(5L);
		verify(itemCardapioJpaRepository).deleteById(5L);
	}

	@Test
	void deveFalharAoAtualizarItemInexistente() {
		when(itemCardapioJpaRepository.findById(99L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> itemAdapter
				.save(new ItemCardapio(99L, 1L, "Fantasma", "Desc", new BigDecimal("10.00"), false, "/f.jpg")))
				.isInstanceOf(ResourceNotFoundException.class)
				.hasMessageContaining("Item de cardápio não encontrado");
	}

	@Test
	void deveAtualizarItemExistente() {
		ItemCardapioJpaEntity entity = new ItemCardapioJpaEntity();
		entity.setId(5L);
		entity.setRestauranteId(1L);
		entity.setNome("Old");
		entity.setDescricao("Desc");
		entity.setPreco(new BigDecimal("10.00"));
		entity.setApenasConsumoLocal(false);
		entity.setCaminhoFoto("/f.jpg");
		when(itemCardapioJpaRepository.findById(5L)).thenReturn(Optional.of(entity));
		when(itemCardapioJpaRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

		ItemCardapio result = itemAdapter
				.save(new ItemCardapio(5L, 1L, "New", "Nova", new BigDecimal("12.00"), true, "/n.jpg"));
		assertThat(result.getNome()).isEqualTo("New");
	}
}
