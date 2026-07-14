package br.com.fiap.restaurantes.application.service;

import java.util.List;

import br.com.fiap.restaurantes.application.port.in.RestauranteUseCase;
import br.com.fiap.restaurantes.application.port.out.RestauranteRepositoryPort;
import br.com.fiap.restaurantes.application.port.out.UsuarioRepositoryPort;
import br.com.fiap.restaurantes.application.exception.BusinessConflictException;
import br.com.fiap.restaurantes.application.exception.ResourceNotFoundException;
import br.com.fiap.restaurantes.domain.model.Restaurante;

public class RestauranteService implements RestauranteUseCase {

	private final RestauranteRepositoryPort restauranteRepository;
	private final UsuarioRepositoryPort usuarioRepository;

	public RestauranteService(RestauranteRepositoryPort restauranteRepository,
			UsuarioRepositoryPort usuarioRepository) {
		this.restauranteRepository = restauranteRepository;
		this.usuarioRepository = usuarioRepository;
	}

	@Override
	public Restaurante criar(String nome, String endereco, String tipoCozinha, String horarioFuncionamento,
			Long donoUsuarioId) {
		validarDono(donoUsuarioId);
		Restaurante restaurante = new Restaurante(nome, endereco, tipoCozinha, horarioFuncionamento, donoUsuarioId);
		return restauranteRepository.save(restaurante);
	}

	@Override
	public List<Restaurante> listar() {
		return restauranteRepository.findAll();
	}

	@Override
	public Restaurante buscarPorId(Long id) {
		return restauranteRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Restaurante não encontrado"));
	}

	@Override
	public Restaurante atualizar(Long id, String nome, String endereco, String tipoCozinha,
			String horarioFuncionamento, Long donoUsuarioId) {
		Restaurante restaurante = buscarPorId(id);
		validarDono(donoUsuarioId);
		restaurante.setNome(nome);
		restaurante.setEndereco(endereco);
		restaurante.setTipoCozinha(tipoCozinha);
		restaurante.setHorarioFuncionamento(horarioFuncionamento);
		restaurante.setDonoUsuarioId(donoUsuarioId);
		return restauranteRepository.save(restaurante);
	}

	@Override
	public void excluir(Long id) {
		if (!restauranteRepository.existsById(id)) {
			throw new ResourceNotFoundException("Restaurante não encontrado");
		}
		if (restauranteRepository.hasItens(id)) {
			throw new BusinessConflictException("Restaurante possui itens de cardápio vinculados");
		}
		restauranteRepository.deleteById(id);
	}

	private void validarDono(Long donoUsuarioId) {
		if (!usuarioRepository.existsById(donoUsuarioId)) {
			throw new ResourceNotFoundException("Dono do restaurante não encontrado");
		}
	}
}
