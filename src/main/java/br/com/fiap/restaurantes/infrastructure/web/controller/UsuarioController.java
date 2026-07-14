package br.com.fiap.restaurantes.infrastructure.web.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.fiap.restaurantes.application.port.in.UsuarioUseCase;
import br.com.fiap.restaurantes.infrastructure.web.dto.UsuarioCreateRequest;
import br.com.fiap.restaurantes.infrastructure.web.dto.UsuarioRequest;
import br.com.fiap.restaurantes.infrastructure.web.dto.UsuarioResponse;
import br.com.fiap.restaurantes.infrastructure.web.mapper.WebMapper;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

	private final UsuarioUseCase usuarioUseCase;

	public UsuarioController(UsuarioUseCase usuarioUseCase) {
		this.usuarioUseCase = usuarioUseCase;
	}

	@PostMapping
	public ResponseEntity<UsuarioResponse> criar(@Valid @RequestBody UsuarioCreateRequest request) {
		var usuario = usuarioUseCase.criar(request.nome(), request.email(), request.senha());
		return ResponseEntity.status(HttpStatus.CREATED).body(WebMapper.toResponse(usuario));
	}

	@GetMapping
	public ResponseEntity<List<UsuarioResponse>> listar() {
		List<UsuarioResponse> response = usuarioUseCase.listar().stream()
				.map(WebMapper::toResponse)
				.collect(Collectors.toList());
		return ResponseEntity.ok(response);
	}

	@GetMapping("/{id}")
	public ResponseEntity<UsuarioResponse> buscar(@PathVariable Long id) {
		return ResponseEntity.ok(WebMapper.toResponse(usuarioUseCase.buscarPorId(id)));
	}

	@PutMapping("/{id}")
	public ResponseEntity<UsuarioResponse> atualizar(@PathVariable Long id,
			@Valid @RequestBody UsuarioRequest request) {
		var usuario = usuarioUseCase.atualizar(id, request.nome(), request.email());
		return ResponseEntity.ok(WebMapper.toResponse(usuario));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> excluir(@PathVariable Long id) {
		usuarioUseCase.excluir(id);
		return ResponseEntity.noContent().build();
	}
}
