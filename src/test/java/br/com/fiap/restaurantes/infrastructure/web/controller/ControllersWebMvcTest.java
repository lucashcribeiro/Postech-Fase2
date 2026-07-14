package br.com.fiap.restaurantes.infrastructure.web.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import br.com.fiap.restaurantes.application.port.in.ItemCardapioUseCase;
import br.com.fiap.restaurantes.application.port.in.RestauranteUseCase;
import br.com.fiap.restaurantes.application.port.in.TipoUsuarioUseCase;
import br.com.fiap.restaurantes.application.port.in.UsuarioUseCase;
import br.com.fiap.restaurantes.application.port.out.TokenServicePort;
import br.com.fiap.restaurantes.domain.model.ItemCardapio;
import br.com.fiap.restaurantes.domain.model.Restaurante;
import br.com.fiap.restaurantes.domain.model.TipoUsuario;
import br.com.fiap.restaurantes.domain.model.Usuario;
import br.com.fiap.restaurantes.infrastructure.web.exception.GlobalExceptionHandler;

@WebMvcTest(controllers = {
		UsuarioController.class,
		TipoUsuarioController.class,
		RestauranteController.class,
		ItemCardapioController.class
})
@AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandler.class)
class ControllersWebMvcTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private UsuarioUseCase usuarioUseCase;

	@MockitoBean
	private TokenServicePort tokenService;

	@MockitoBean
	private TipoUsuarioUseCase tipoUsuarioUseCase;

	@MockitoBean
	private RestauranteUseCase restauranteUseCase;

	@MockitoBean
	private ItemCardapioUseCase itemCardapioUseCase;

	@Test
	void deveExporCrudDeUsuario() throws Exception {
		Usuario usuario = new Usuario(1L, "Lucas", "lucas@email.com");
		when(usuarioUseCase.criar(any(), any(), any())).thenReturn(usuario);
		when(usuarioUseCase.listar()).thenReturn(List.of(usuario));
		when(usuarioUseCase.buscarPorId(1L)).thenReturn(usuario);
		when(usuarioUseCase.atualizar(eq(1L), any(), any())).thenReturn(usuario);
		doNothing().when(usuarioUseCase).excluir(1L);

		mockMvc.perform(post("/usuarios").contentType(MediaType.APPLICATION_JSON)
						.content("{\"nome\":\"Lucas\",\"email\":\"lucas@email.com\",\"senha\":\"senha123\"}"))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").value(1));
		mockMvc.perform(get("/usuarios")).andExpect(status().isOk());
		mockMvc.perform(get("/usuarios/1")).andExpect(status().isOk());
		mockMvc.perform(put("/usuarios/1").contentType(MediaType.APPLICATION_JSON)
						.content("{\"nome\":\"Lucas\",\"email\":\"lucas@email.com\"}"))
				.andExpect(status().isOk());
		mockMvc.perform(delete("/usuarios/1")).andExpect(status().isNoContent());
	}

	@Test
	void deveExporTiposEAssociacoes() throws Exception {
		TipoUsuario tipo = new TipoUsuario(1L, "Cliente");
		when(tipoUsuarioUseCase.criar(any())).thenReturn(tipo);
		when(tipoUsuarioUseCase.listar()).thenReturn(List.of(tipo));
		when(tipoUsuarioUseCase.buscarPorId(1L)).thenReturn(tipo);
		when(tipoUsuarioUseCase.atualizar(eq(1L), any())).thenReturn(tipo);
		when(tipoUsuarioUseCase.listarTiposDoUsuario(1L)).thenReturn(Set.of(tipo));
		doNothing().when(tipoUsuarioUseCase).excluir(1L);
		doNothing().when(tipoUsuarioUseCase).associarAoUsuario(1L, 1L);
		doNothing().when(tipoUsuarioUseCase).desassociarDoUsuario(1L, 1L);

		mockMvc.perform(post("/tipos-usuario").contentType(MediaType.APPLICATION_JSON)
						.content("{\"nome\":\"Cliente\"}"))
				.andExpect(status().isCreated());
		mockMvc.perform(get("/tipos-usuario")).andExpect(status().isOk());
		mockMvc.perform(get("/tipos-usuario/1")).andExpect(status().isOk());
		mockMvc.perform(put("/tipos-usuario/1").contentType(MediaType.APPLICATION_JSON)
						.content("{\"nome\":\"Cliente\"}"))
				.andExpect(status().isOk());
		mockMvc.perform(delete("/tipos-usuario/1")).andExpect(status().isNoContent());
		mockMvc.perform(put("/usuarios/1/tipos-usuario/1")).andExpect(status().isNoContent());
		mockMvc.perform(delete("/usuarios/1/tipos-usuario/1")).andExpect(status().isNoContent());
		mockMvc.perform(get("/usuarios/1/tipos-usuario")).andExpect(status().isOk());
	}

	@Test
	void deveExporCrudDeRestaurante() throws Exception {
		Restaurante restaurante = new Restaurante(1L, "Cantina", "Rua 1", "Italiana", "11h-23h", 1L);
		when(restauranteUseCase.criar(any(), any(), any(), any(), anyLong())).thenReturn(restaurante);
		when(restauranteUseCase.listar()).thenReturn(List.of(restaurante));
		when(restauranteUseCase.buscarPorId(1L)).thenReturn(restaurante);
		when(restauranteUseCase.atualizar(eq(1L), any(), any(), any(), any(), anyLong())).thenReturn(restaurante);
		doNothing().when(restauranteUseCase).excluir(1L);

		String body = """
				{"nome":"Cantina","endereco":"Rua 1","tipoCozinha":"Italiana","horarioFuncionamento":"11h-23h","donoUsuarioId":1}
				""";
		mockMvc.perform(post("/restaurantes").contentType(MediaType.APPLICATION_JSON).content(body))
				.andExpect(status().isCreated());
		mockMvc.perform(get("/restaurantes")).andExpect(status().isOk());
		mockMvc.perform(get("/restaurantes/1")).andExpect(status().isOk());
		mockMvc.perform(put("/restaurantes/1").contentType(MediaType.APPLICATION_JSON).content(body))
				.andExpect(status().isOk());
		mockMvc.perform(delete("/restaurantes/1")).andExpect(status().isNoContent());
	}

	@Test
	void deveExporCrudDeItem() throws Exception {
		ItemCardapio item = new ItemCardapio(1L, 1L, "Lasanha", "Desc", new BigDecimal("49.90"), false, "/f.jpg");
		when(itemCardapioUseCase.criar(anyLong(), any(), any(), any(), anyBoolean(), any())).thenReturn(item);
		when(itemCardapioUseCase.listarPorRestaurante(1L)).thenReturn(List.of(item));
		when(itemCardapioUseCase.buscarPorId(1L)).thenReturn(item);
		when(itemCardapioUseCase.atualizar(eq(1L), any(), any(), any(), anyBoolean(), any())).thenReturn(item);
		doNothing().when(itemCardapioUseCase).excluir(1L);

		String body = """
				{"nome":"Lasanha","descricao":"Desc","preco":49.90,"apenasConsumoLocal":false,"caminhoFoto":"/f.jpg"}
				""";
		mockMvc.perform(post("/restaurantes/1/itens-cardapio").contentType(MediaType.APPLICATION_JSON).content(body))
				.andExpect(status().isCreated());
		mockMvc.perform(get("/restaurantes/1/itens-cardapio")).andExpect(status().isOk());
		mockMvc.perform(get("/itens-cardapio/1")).andExpect(status().isOk());
		mockMvc.perform(put("/itens-cardapio/1").contentType(MediaType.APPLICATION_JSON).content(body))
				.andExpect(status().isOk());
		mockMvc.perform(delete("/itens-cardapio/1")).andExpect(status().isNoContent());
	}
}
