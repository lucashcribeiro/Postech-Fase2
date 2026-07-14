package br.com.fiap.restaurantes.application.port.in;

import java.util.List;

import br.com.fiap.restaurantes.domain.model.Restaurante;

public interface RestauranteUseCase {

	Restaurante criar(String nome, String endereco, String tipoCozinha, String horarioFuncionamento,
			Long donoUsuarioId);

	@SomenteLeitura
	List<Restaurante> listar();

	@SomenteLeitura
	Restaurante buscarPorId(Long id);

	Restaurante atualizar(Long id, String nome, String endereco, String tipoCozinha, String horarioFuncionamento,
			Long donoUsuarioId);

	void excluir(Long id);
}
