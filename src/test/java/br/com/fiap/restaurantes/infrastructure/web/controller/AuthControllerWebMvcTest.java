package br.com.fiap.restaurantes.infrastructure.web.controller;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import br.com.fiap.restaurantes.application.exception.CredenciaisInvalidasException;
import br.com.fiap.restaurantes.application.port.in.AutenticacaoUseCase;
import br.com.fiap.restaurantes.application.port.out.TokenServicePort;
import br.com.fiap.restaurantes.infrastructure.web.exception.GlobalExceptionHandler;

@WebMvcTest(controllers = AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandler.class)
class AuthControllerWebMvcTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private AutenticacaoUseCase autenticacaoUseCase;

	@MockitoBean
	private TokenServicePort tokenService;

	@Test
	void deveAutenticarComSucesso() throws Exception {
		when(autenticacaoUseCase.autenticar("lucas@email.com", "senha123")).thenReturn("jwt-token");

		mockMvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
						.content("{\"email\":\"lucas@email.com\",\"senha\":\"senha123\"}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.token").value("jwt-token"))
				.andExpect(jsonPath("$.tipo").value("Bearer"));
	}

	@Test
	void deveRetornar401ComCredenciaisInvalidas() throws Exception {
		when(autenticacaoUseCase.autenticar(eq("lucas@email.com"), eq("errada")))
				.thenThrow(new CredenciaisInvalidasException("Email ou senha inválidos"));

		mockMvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
						.content("{\"email\":\"lucas@email.com\",\"senha\":\"errada\"}"))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.status").value(401));
	}

	@Test
	void deveRetornar400ComEmailInvalido() throws Exception {
		mockMvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
						.content("{\"email\":\"nao-eh-email\",\"senha\":\"senha123\"}"))
				.andExpect(status().isBadRequest());

		Mockito.verifyNoInteractions(autenticacaoUseCase);
	}

	@Test
	void deveRetornar400ComSenhaEmBranco() throws Exception {
		mockMvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
						.content("{\"email\":\"lucas@email.com\",\"senha\":\"\"}"))
				.andExpect(status().isBadRequest());

		Mockito.verifyNoInteractions(autenticacaoUseCase);
	}
}
