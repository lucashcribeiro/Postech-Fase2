package br.com.fiap.restaurantes.infrastructure.web.exception;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import br.com.fiap.restaurantes.application.port.in.UsuarioUseCase;
import br.com.fiap.restaurantes.domain.exception.BusinessConflictException;
import br.com.fiap.restaurantes.domain.exception.DomainException;
import br.com.fiap.restaurantes.domain.exception.ResourceNotFoundException;
import br.com.fiap.restaurantes.infrastructure.web.controller.UsuarioController;

@WebMvcTest(controllers = UsuarioController.class)
@Import(GlobalExceptionHandler.class)
class GlobalExceptionHandlerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private UsuarioUseCase usuarioUseCase;

	@Test
	void deveMapear404() throws Exception {
		when(usuarioUseCase.buscarPorId(99L)).thenThrow(new ResourceNotFoundException("Usuário não encontrado"));
		mockMvc.perform(get("/usuarios/99"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.status").value(404))
				.andExpect(jsonPath("$.titulo").value("Recurso não encontrado"));
	}

	@Test
	void deveMapear409() throws Exception {
		when(usuarioUseCase.criar("Ana", "ana@email.com"))
				.thenThrow(new BusinessConflictException("Email já cadastrado"));
		mockMvc.perform(post("/usuarios")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"nome":"Ana","email":"ana@email.com"}
								"""))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.status").value(409));
	}

	@Test
	void deveMapear400DeDominio() throws Exception {
		when(usuarioUseCase.criar("Ana", "ana@email.com"))
				.thenThrow(new DomainException("Nome inválido"));
		mockMvc.perform(post("/usuarios")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"nome":"Ana","email":"ana@email.com"}
								"""))
				.andExpect(status().isBadRequest());
	}

	@Test
	void deveMapear400DeValidacao() throws Exception {
		mockMvc.perform(post("/usuarios")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"nome":"","email":"invalido"}
								"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.status").value(400));
	}

	@Test
	void deveMapear400DeJsonMalformado() throws Exception {
		mockMvc.perform(post("/usuarios")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"nome":"Ana","email":
								"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.status").value(400));
	}

	@Test
	void deveMapear400DeTipoDePathInvalido() throws Exception {
		mockMvc.perform(get("/usuarios/abc"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.status").value(400));
	}

	@Test
	void deveMapear409DeIntegridade() throws Exception {
		when(usuarioUseCase.criar("Ana", "ana@email.com"))
				.thenThrow(new org.springframework.dao.DataIntegrityViolationException("duplicate"));
		mockMvc.perform(post("/usuarios")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"nome":"Ana","email":"ana@email.com"}
								"""))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.status").value(409));
	}
}
