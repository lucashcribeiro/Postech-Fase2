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

import br.com.fiap.restaurantes.application.port.in.TipoUsuarioUseCase;
import br.com.fiap.restaurantes.infrastructure.web.dto.TipoUsuarioRequest;
import br.com.fiap.restaurantes.infrastructure.web.dto.TipoUsuarioResponse;
import br.com.fiap.restaurantes.infrastructure.web.mapper.WebMapper;
import jakarta.validation.Valid;

@RestController
@RequestMapping
public class TipoUsuarioController {

	private final TipoUsuarioUseCase tipoUsuarioUseCase;

	public TipoUsuarioController(TipoUsuarioUseCase tipoUsuarioUseCase) {
		this.tipoUsuarioUseCase = tipoUsuarioUseCase;
	}

	@PostMapping("/tipos-usuario")
	public ResponseEntity<TipoUsuarioResponse> criar(@Valid @RequestBody TipoUsuarioRequest request) {
		var tipo = tipoUsuarioUseCase.criar(request.nome());
		return ResponseEntity.status(HttpStatus.CREATED).body(WebMapper.toResponse(tipo));
	}

	@GetMapping("/tipos-usuario")
	public ResponseEntity<List<TipoUsuarioResponse>> listar() {
		List<TipoUsuarioResponse> response = tipoUsuarioUseCase.listar().stream()
				.map(WebMapper::toResponse)
				.collect(Collectors.toList());
		return ResponseEntity.ok(response);
	}

	@GetMapping("/tipos-usuario/{id}")
	public ResponseEntity<TipoUsuarioResponse> buscar(@PathVariable Long id) {
		return ResponseEntity.ok(WebMapper.toResponse(tipoUsuarioUseCase.buscarPorId(id)));
	}

	@PutMapping("/tipos-usuario/{id}")
	public ResponseEntity<TipoUsuarioResponse> atualizar(@PathVariable Long id,
			@Valid @RequestBody TipoUsuarioRequest request) {
		var tipo = tipoUsuarioUseCase.atualizar(id, request.nome());
		return ResponseEntity.ok(WebMapper.toResponse(tipo));
	}

	@DeleteMapping("/tipos-usuario/{id}")
	public ResponseEntity<Void> excluir(@PathVariable Long id) {
		tipoUsuarioUseCase.excluir(id);
		return ResponseEntity.noContent().build();
	}

	@PutMapping("/usuarios/{usuarioId}/tipos-usuario/{tipoId}")
	public ResponseEntity<Void> associar(@PathVariable Long usuarioId, @PathVariable Long tipoId) {
		tipoUsuarioUseCase.associarAoUsuario(usuarioId, tipoId);
		return ResponseEntity.noContent().build();
	}

	@DeleteMapping("/usuarios/{usuarioId}/tipos-usuario/{tipoId}")
	public ResponseEntity<Void> desassociar(@PathVariable Long usuarioId, @PathVariable Long tipoId) {
		tipoUsuarioUseCase.desassociarDoUsuario(usuarioId, tipoId);
		return ResponseEntity.noContent().build();
	}

	@GetMapping("/usuarios/{usuarioId}/tipos-usuario")
	public ResponseEntity<List<TipoUsuarioResponse>> listarTiposDoUsuario(@PathVariable Long usuarioId) {
		List<TipoUsuarioResponse> response = tipoUsuarioUseCase.listarTiposDoUsuario(usuarioId).stream()
				.map(WebMapper::toResponse)
				.collect(Collectors.toList());
		return ResponseEntity.ok(response);
	}
}
