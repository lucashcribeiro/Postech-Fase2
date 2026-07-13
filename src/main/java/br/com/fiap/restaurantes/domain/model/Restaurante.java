package br.com.fiap.restaurantes.domain.model;

import br.com.fiap.restaurantes.domain.exception.DomainException;

public class Restaurante {

	private Long id;
	private String nome;
	private String endereco;
	private String tipoCozinha;
	private String horarioFuncionamento;
	private Long donoUsuarioId;

	public Restaurante(String nome, String endereco, String tipoCozinha, String horarioFuncionamento,
			Long donoUsuarioId) {
		setNome(nome);
		setEndereco(endereco);
		setTipoCozinha(tipoCozinha);
		setHorarioFuncionamento(horarioFuncionamento);
		setDonoUsuarioId(donoUsuarioId);
	}

	public Restaurante(Long id, String nome, String endereco, String tipoCozinha, String horarioFuncionamento,
			Long donoUsuarioId) {
		this(nome, endereco, tipoCozinha, horarioFuncionamento, donoUsuarioId);
		this.id = id;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		if (nome == null || nome.isBlank()) {
			throw new DomainException("Nome do restaurante é obrigatório");
		}
		this.nome = nome.trim();
	}

	public String getEndereco() {
		return endereco;
	}

	public void setEndereco(String endereco) {
		if (endereco == null || endereco.isBlank()) {
			throw new DomainException("Endereço do restaurante é obrigatório");
		}
		this.endereco = endereco.trim();
	}

	public String getTipoCozinha() {
		return tipoCozinha;
	}

	public void setTipoCozinha(String tipoCozinha) {
		if (tipoCozinha == null || tipoCozinha.isBlank()) {
			throw new DomainException("Tipo de cozinha é obrigatório");
		}
		this.tipoCozinha = tipoCozinha.trim();
	}

	public String getHorarioFuncionamento() {
		return horarioFuncionamento;
	}

	public void setHorarioFuncionamento(String horarioFuncionamento) {
		if (horarioFuncionamento == null || horarioFuncionamento.isBlank()) {
			throw new DomainException("Horário de funcionamento é obrigatório");
		}
		this.horarioFuncionamento = horarioFuncionamento.trim();
	}

	public Long getDonoUsuarioId() {
		return donoUsuarioId;
	}

	public void setDonoUsuarioId(Long donoUsuarioId) {
		if (donoUsuarioId == null) {
			throw new DomainException("Dono do restaurante é obrigatório");
		}
		this.donoUsuarioId = donoUsuarioId;
	}
}
