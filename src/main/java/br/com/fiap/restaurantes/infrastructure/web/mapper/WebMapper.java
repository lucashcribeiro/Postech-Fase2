package br.com.fiap.restaurantes.infrastructure.web.mapper;

import java.util.List;
import java.util.stream.Collectors;

import br.com.fiap.restaurantes.domain.model.ItemCardapio;
import br.com.fiap.restaurantes.domain.model.Restaurante;
import br.com.fiap.restaurantes.domain.model.TipoUsuario;
import br.com.fiap.restaurantes.domain.model.Usuario;
import br.com.fiap.restaurantes.infrastructure.web.dto.ItemCardapioResponse;
import br.com.fiap.restaurantes.infrastructure.web.dto.RestauranteResponse;
import br.com.fiap.restaurantes.infrastructure.web.dto.TipoUsuarioResponse;
import br.com.fiap.restaurantes.infrastructure.web.dto.UsuarioResponse;

public final class WebMapper {

	private WebMapper() {
	}

	public static UsuarioResponse toResponse(Usuario usuario) {
		List<TipoUsuarioResponse> tipos = usuario.getTipos().stream()
				.map(WebMapper::toResponse)
				.collect(Collectors.toList());
		return new UsuarioResponse(usuario.getId(), usuario.getNome(), usuario.getEmail().value(), tipos);
	}

	public static TipoUsuarioResponse toResponse(TipoUsuario tipo) {
		return new TipoUsuarioResponse(tipo.getId(), tipo.getNome());
	}

	public static RestauranteResponse toResponse(Restaurante restaurante) {
		return new RestauranteResponse(
				restaurante.getId(),
				restaurante.getNome(),
				restaurante.getEndereco(),
				restaurante.getTipoCozinha(),
				restaurante.getHorarioFuncionamento(),
				restaurante.getDonoUsuarioId());
	}

	public static ItemCardapioResponse toResponse(ItemCardapio item) {
		return new ItemCardapioResponse(
				item.getId(),
				item.getRestauranteId(),
				item.getNome(),
				item.getDescricao(),
				item.getPreco(),
				item.isApenasConsumoLocal(),
				item.getCaminhoFoto());
	}
}
