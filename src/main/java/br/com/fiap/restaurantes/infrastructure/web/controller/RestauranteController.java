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

import br.com.fiap.restaurantes.application.port.in.RestauranteUseCase;
import br.com.fiap.restaurantes.infrastructure.web.dto.RestauranteRequest;
import br.com.fiap.restaurantes.infrastructure.web.dto.RestauranteResponse;
import br.com.fiap.restaurantes.infrastructure.web.mapper.WebMapper;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/restaurantes")
public class RestauranteController {

	private final RestauranteUseCase restauranteUseCase;

	public RestauranteController(RestauranteUseCase restauranteUseCase) {
		this.restauranteUseCase = restauranteUseCase;
	}

	@PostMapping
	public ResponseEntity<RestauranteResponse> criar(@Valid @RequestBody RestauranteRequest request) {
		var restaurante = restauranteUseCase.criar(
				request.nome(),
				request.endereco(),
				request.tipoCozinha(),
				request.horarioFuncionamento(),
				request.donoUsuarioId());
		return ResponseEntity.status(HttpStatus.CREATED).body(WebMapper.toResponse(restaurante));
	}

	@GetMapping
	public ResponseEntity<List<RestauranteResponse>> listar() {
		List<RestauranteResponse> response = restauranteUseCase.listar().stream()
				.map(WebMapper::toResponse)
				.collect(Collectors.toList());
		return ResponseEntity.ok(response);
	}

	@GetMapping("/{id}")
	public ResponseEntity<RestauranteResponse> buscar(@PathVariable Long id) {
		return ResponseEntity.ok(WebMapper.toResponse(restauranteUseCase.buscarPorId(id)));
	}

	@PutMapping("/{id}")
	public ResponseEntity<RestauranteResponse> atualizar(@PathVariable Long id,
			@Valid @RequestBody RestauranteRequest request) {
		var restaurante = restauranteUseCase.atualizar(
				id,
				request.nome(),
				request.endereco(),
				request.tipoCozinha(),
				request.horarioFuncionamento(),
				request.donoUsuarioId());
		return ResponseEntity.ok(WebMapper.toResponse(restaurante));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> excluir(@PathVariable Long id) {
		restauranteUseCase.excluir(id);
		return ResponseEntity.noContent().build();
	}
}
