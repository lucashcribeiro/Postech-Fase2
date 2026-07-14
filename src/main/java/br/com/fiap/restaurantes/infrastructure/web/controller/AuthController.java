package br.com.fiap.restaurantes.infrastructure.web.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.fiap.restaurantes.application.port.in.AutenticacaoUseCase;
import br.com.fiap.restaurantes.infrastructure.web.dto.LoginRequest;
import br.com.fiap.restaurantes.infrastructure.web.dto.TokenResponse;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/auth")
public class AuthController {

	private final AutenticacaoUseCase autenticacaoUseCase;

	public AuthController(AutenticacaoUseCase autenticacaoUseCase) {
		this.autenticacaoUseCase = autenticacaoUseCase;
	}

	@PostMapping("/login")
	public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest request) {
		String token = autenticacaoUseCase.autenticar(request.email(), request.senha());
		return ResponseEntity.ok(new TokenResponse(token, "Bearer"));
	}
}
