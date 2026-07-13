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

import br.com.fiap.restaurantes.application.port.in.ItemCardapioUseCase;
import br.com.fiap.restaurantes.infrastructure.web.dto.ItemCardapioRequest;
import br.com.fiap.restaurantes.infrastructure.web.dto.ItemCardapioResponse;
import br.com.fiap.restaurantes.infrastructure.web.mapper.WebMapper;
import jakarta.validation.Valid;

@RestController
@RequestMapping
public class ItemCardapioController {

	private final ItemCardapioUseCase itemCardapioUseCase;

	public ItemCardapioController(ItemCardapioUseCase itemCardapioUseCase) {
		this.itemCardapioUseCase = itemCardapioUseCase;
	}

	@PostMapping("/restaurantes/{restauranteId}/itens-cardapio")
	public ResponseEntity<ItemCardapioResponse> criar(@PathVariable Long restauranteId,
			@Valid @RequestBody ItemCardapioRequest request) {
		var item = itemCardapioUseCase.criar(
				restauranteId,
				request.nome(),
				request.descricao(),
				request.preco(),
				request.apenasConsumoLocal(),
				request.caminhoFoto());
		return ResponseEntity.status(HttpStatus.CREATED).body(WebMapper.toResponse(item));
	}

	@GetMapping("/restaurantes/{restauranteId}/itens-cardapio")
	public ResponseEntity<List<ItemCardapioResponse>> listarPorRestaurante(@PathVariable Long restauranteId) {
		List<ItemCardapioResponse> response = itemCardapioUseCase.listarPorRestaurante(restauranteId).stream()
				.map(WebMapper::toResponse)
				.collect(Collectors.toList());
		return ResponseEntity.ok(response);
	}

	@GetMapping("/itens-cardapio/{id}")
	public ResponseEntity<ItemCardapioResponse> buscar(@PathVariable Long id) {
		return ResponseEntity.ok(WebMapper.toResponse(itemCardapioUseCase.buscarPorId(id)));
	}

	@PutMapping("/itens-cardapio/{id}")
	public ResponseEntity<ItemCardapioResponse> atualizar(@PathVariable Long id,
			@Valid @RequestBody ItemCardapioRequest request) {
		var item = itemCardapioUseCase.atualizar(
				id,
				request.nome(),
				request.descricao(),
				request.preco(),
				request.apenasConsumoLocal(),
				request.caminhoFoto());
		return ResponseEntity.ok(WebMapper.toResponse(item));
	}

	@DeleteMapping("/itens-cardapio/{id}")
	public ResponseEntity<Void> excluir(@PathVariable Long id) {
		itemCardapioUseCase.excluir(id);
		return ResponseEntity.noContent().build();
	}
}
