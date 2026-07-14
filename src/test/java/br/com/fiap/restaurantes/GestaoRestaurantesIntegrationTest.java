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
import org.springframework.http.HttpHeaders;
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
@EnabledIf(value = "br.com.fiap.restaurantes.support.DockerAvailability#isDockerAvailable",
		disabledReason = "Docker indisponível — os testes de integração (Testcontainers) exigem Docker em execução")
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
		long usuarioId = registrar("Lucas Ribeiro", "lucas@email.com", "senha123");
		String token = login("lucas@email.com", "senha123");

		long clienteId = tipoId("Cliente", token);
		long donoId = tipoId("Dono de Restaurante", token);

		mockMvc.perform(put("/usuarios/{usuarioId}/tipos-usuario/{tipoId}", usuarioId, clienteId)
						.header(HttpHeaders.AUTHORIZATION, bearer(token)))
				.andExpect(status().isNoContent());
		mockMvc.perform(put("/usuarios/{usuarioId}/tipos-usuario/{tipoId}", usuarioId, donoId)
						.header(HttpHeaders.AUTHORIZATION, bearer(token)))
				.andExpect(status().isNoContent());

		mockMvc.perform(get("/usuarios/{usuarioId}/tipos-usuario", usuarioId)
						.header(HttpHeaders.AUTHORIZATION, bearer(token)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(2));

		mockMvc.perform(delete("/usuarios/{usuarioId}/tipos-usuario/{tipoId}", usuarioId, clienteId)
						.header(HttpHeaders.AUTHORIZATION, bearer(token)))
				.andExpect(status().isNoContent());

		mockMvc.perform(get("/usuarios/{usuarioId}/tipos-usuario", usuarioId)
						.header(HttpHeaders.AUTHORIZATION, bearer(token)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(1));

		// o usuário agora é Dono de Restaurante; um novo login traz o papel no token
		String donoToken = login("lucas@email.com", "senha123");

		MvcResult restauranteResult = mockMvc.perform(post("/restaurantes")
						.header(HttpHeaders.AUTHORIZATION, bearer(donoToken))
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

		long restauranteId = objectMapper.readTree(restauranteResult.getResponse().getContentAsString())
				.get("id").asLong();

		mockMvc.perform(post("/restaurantes/{id}/itens-cardapio", restauranteId)
						.header(HttpHeaders.AUTHORIZATION, bearer(donoToken))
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

		mockMvc.perform(get("/restaurantes/{id}/itens-cardapio", restauranteId)
						.header(HttpHeaders.AUTHORIZATION, bearer(donoToken)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(1));
	}

	@Test
	void deveRetornar409ParaEmailDuplicado() throws Exception {
		registrar("Ana", "ana@email.com", "senha123");

		mockMvc.perform(post("/usuarios")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"nome":"Ana 2","email":"ana@email.com","senha":"senha123"}
								"""))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.status").value(409));
	}

	@Test
	void deveRetornar400ParaPrecoInvalido() throws Exception {
		long usuarioId = registrar("Pedro", "pedro@email.com", "senha123");
		String donoToken = tornarDono(usuarioId, "pedro@email.com", "senha123");

		MvcResult restauranteResult = mockMvc.perform(post("/restaurantes")
						.header(HttpHeaders.AUTHORIZATION, bearer(donoToken))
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
		long restauranteId = objectMapper.readTree(restauranteResult.getResponse().getContentAsString())
				.get("id").asLong();

		mockMvc.perform(post("/restaurantes/{id}/itens-cardapio", restauranteId)
						.header(HttpHeaders.AUTHORIZATION, bearer(donoToken))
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
	void deveExporHealthCheckComStatusUp() throws Exception {
		mockMvc.perform(get("/actuator/health"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("UP"));
	}

	@Test
	void deveRetornar404ParaDonoInexistente() throws Exception {
		long usuarioId = registrar("Marta", "marta@email.com", "senha123");
		String donoToken = tornarDono(usuarioId, "marta@email.com", "senha123");

		mockMvc.perform(post("/restaurantes")
						.header(HttpHeaders.AUTHORIZATION, bearer(donoToken))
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

	@Test
	void deveRetornar401SemToken() throws Exception {
		mockMvc.perform(get("/usuarios"))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.status").value(401));
	}

	@Test
	void deveRetornar401ComCredenciaisInvalidas() throws Exception {
		registrar("Bia", "bia@email.com", "senha123");

		mockMvc.perform(post("/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"email":"bia@email.com","senha":"senha-errada"}
								"""))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.status").value(401));
	}

	@Test
	void deveRetornar403ParaClienteCriandoRestaurante() throws Exception {
		long usuarioId = registrar("Caio", "caio@email.com", "senha123");
		String token = login("caio@email.com", "senha123");
		long clienteId = tipoId("Cliente", token);
		mockMvc.perform(put("/usuarios/{u}/tipos-usuario/{t}", usuarioId, clienteId)
						.header(HttpHeaders.AUTHORIZATION, bearer(token)))
				.andExpect(status().isNoContent());
		String clienteToken = login("caio@email.com", "senha123");

		mockMvc.perform(post("/restaurantes")
						.header(HttpHeaders.AUTHORIZATION, bearer(clienteToken))
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "nome":"Proibido",
								  "endereco":"Rua 9",
								  "tipoCozinha":"Fast",
								  "horarioFuncionamento":"24h",
								  "donoUsuarioId":%d
								}
								""".formatted(usuarioId)))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.status").value(403));
	}

	private long registrar(String nome, String email, String senha) throws Exception {
		MvcResult result = mockMvc.perform(post("/usuarios")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"nome":"%s","email":"%s","senha":"%s"}
								""".formatted(nome, email, senha)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").exists())
				.andReturn();
		return objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();
	}

	private String login(String email, String senha) throws Exception {
		MvcResult result = mockMvc.perform(post("/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"email":"%s","senha":"%s"}
								""".formatted(email, senha)))
				.andExpect(status().isOk())
				.andReturn();
		return objectMapper.readTree(result.getResponse().getContentAsString()).get("token").asText();
	}

	private long tipoId(String nome, String token) throws Exception {
		MvcResult result = mockMvc.perform(get("/tipos-usuario")
						.header(HttpHeaders.AUTHORIZATION, bearer(token)))
				.andExpect(status().isOk())
				.andReturn();
		for (JsonNode tipo : objectMapper.readTree(result.getResponse().getContentAsString())) {
			if (nome.equals(tipo.get("nome").asText())) {
				return tipo.get("id").asLong();
			}
		}
		throw new AssertionError("Tipo de usuário não encontrado no seed: " + nome);
	}

	private String tornarDono(long usuarioId, String email, String senha) throws Exception {
		String token = login(email, senha);
		long donoId = tipoId("Dono de Restaurante", token);
		mockMvc.perform(put("/usuarios/{u}/tipos-usuario/{t}", usuarioId, donoId)
						.header(HttpHeaders.AUTHORIZATION, bearer(token)))
				.andExpect(status().isNoContent());
		return login(email, senha);
	}

	private String bearer(String token) {
		return "Bearer " + token;
	}
}
