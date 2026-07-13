package br.com.fiap.restaurantes;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.junit.jupiter.api.condition.EnabledIf;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import br.com.fiap.restaurantes.support.DockerAvailability;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
@EnabledIf("br.com.fiap.restaurantes.support.DockerAvailability#isDockerAvailable")
class GestaoRestaurantesIntegrationTest {

	@Container
	static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
			.withDatabaseName("gestao_restaurantes")
			.withUsername("postgres")
			.withPassword("postgres");

	@DynamicPropertySource
	static void configureProperties(DynamicPropertyRegistry registry) {
		registry.add("spring.datasource.url", postgres::getJdbcUrl);
		registry.add("spring.datasource.username", postgres::getUsername);
		registry.add("spring.datasource.password", postgres::getPassword);
	}

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@Test
	void deveAssociarDoisTiposAoMesmoUsuarioECriarRestauranteComCardapio() throws Exception {
		MvcResult usuarioResult = mockMvc.perform(post("/usuarios")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"nome":"Lucas Ribeiro","email":"lucas@email.com"}
								"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").exists())
				.andReturn();

		Long usuarioId = objectMapper.readTree(usuarioResult.getResponse().getContentAsString()).get("id").asLong();

		MvcResult tiposResult = mockMvc.perform(get("/tipos-usuario"))
				.andExpect(status().isOk())
				.andReturn();
		JsonNode tipos = objectMapper.readTree(tiposResult.getResponse().getContentAsString());
		assertThat(tipos).hasSizeGreaterThanOrEqualTo(2);

		Long clienteId = null;
		Long donoId = null;
		for (JsonNode tipo : tipos) {
			if ("Cliente".equals(tipo.get("nome").asText())) {
				clienteId = tipo.get("id").asLong();
			}
			if ("Dono de Restaurante".equals(tipo.get("nome").asText())) {
				donoId = tipo.get("id").asLong();
			}
		}
		assertThat(clienteId).isNotNull();
		assertThat(donoId).isNotNull();

		mockMvc.perform(put("/usuarios/{usuarioId}/tipos-usuario/{tipoId}", usuarioId, clienteId))
				.andExpect(status().isNoContent());
		mockMvc.perform(put("/usuarios/{usuarioId}/tipos-usuario/{tipoId}", usuarioId, donoId))
				.andExpect(status().isNoContent());

		mockMvc.perform(get("/usuarios/{usuarioId}/tipos-usuario", usuarioId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(2));

		mockMvc.perform(delete("/usuarios/{usuarioId}/tipos-usuario/{tipoId}", usuarioId, clienteId))
				.andExpect(status().isNoContent());

		mockMvc.perform(get("/usuarios/{usuarioId}/tipos-usuario", usuarioId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(1));

		MvcResult restauranteResult = mockMvc.perform(post("/restaurantes")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "nome":"Cantina da Praça",
								  "endereco":"Rua das Flores, 100",
								  "tipoCozinha":"Italiana",
								  "horarioFuncionamento":"Seg a Sáb, 11h às 23h",
								  "donoUsuarioId":%d
								}
								""".formatted(usuarioId)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.donoUsuarioId").value(usuarioId))
				.andReturn();

		Long restauranteId = objectMapper.readTree(restauranteResult.getResponse().getContentAsString())
				.get("id").asLong();

		mockMvc.perform(post("/restaurantes/{id}/itens-cardapio", restauranteId)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "nome":"Lasanha à Bolonhesa",
								  "descricao":"Lasanha artesanal com molho bolonhesa",
								  "preco":49.90,
								  "apenasConsumoLocal":false,
								  "caminhoFoto":"/imagens/lasanha-bolonhesa.jpg"
								}
								"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.preco").value(49.90));

		mockMvc.perform(get("/restaurantes/{id}/itens-cardapio", restauranteId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(1));
	}

	@Test
	void deveRetornar409ParaEmailDuplicado() throws Exception {
		mockMvc.perform(post("/usuarios")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"nome":"Ana","email":"ana@email.com"}
								"""))
				.andExpect(status().isCreated());

		mockMvc.perform(post("/usuarios")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"nome":"Ana 2","email":"ana@email.com"}
								"""))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.status").value(409));
	}

	@Test
	void deveRetornar400ParaPrecoInvalido() throws Exception {
		MvcResult usuarioResult = mockMvc.perform(post("/usuarios")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"nome":"Pedro","email":"pedro@email.com"}
								"""))
				.andExpect(status().isCreated())
				.andReturn();
		Long usuarioId = objectMapper.readTree(usuarioResult.getResponse().getContentAsString()).get("id").asLong();

		MvcResult restauranteResult = mockMvc.perform(post("/restaurantes")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "nome":"Bistro",
								  "endereco":"Rua 2",
								  "tipoCozinha":"Francesa",
								  "horarioFuncionamento":"12h-22h",
								  "donoUsuarioId":%d
								}
								""".formatted(usuarioId)))
				.andExpect(status().isCreated())
				.andReturn();
		Long restauranteId = objectMapper.readTree(restauranteResult.getResponse().getContentAsString())
				.get("id").asLong();

		mockMvc.perform(post("/restaurantes/{id}/itens-cardapio", restauranteId)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "nome":"Prato",
								  "descricao":"Desc",
								  "preco":0,
								  "apenasConsumoLocal":true,
								  "caminhoFoto":"/foto.jpg"
								}
								"""))
				.andExpect(status().isBadRequest());
	}

	@Test
	void deveRetornar404ParaDonoInexistente() throws Exception {
		mockMvc.perform(post("/restaurantes")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "nome":"Ghost",
								  "endereco":"Rua X",
								  "tipoCozinha":"Variada",
								  "horarioFuncionamento":"10h-20h",
								  "donoUsuarioId":99999
								}
								"""))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.status").value(404));
	}
}
