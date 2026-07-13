package br.com.fiap.restaurantes.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "restaurante")
public class RestauranteJpaEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, length = 150)
	private String nome;

	@Column(nullable = false, length = 300)
	private String endereco;

	@Column(name = "tipo_cozinha", nullable = false, length = 100)
	private String tipoCozinha;

	@Column(name = "horario_funcionamento", nullable = false, length = 200)
	private String horarioFuncionamento;

	@Column(name = "dono_usuario_id", nullable = false)
	private Long donoUsuarioId;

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
		this.nome = nome;
	}

	public String getEndereco() {
		return endereco;
	}

	public void setEndereco(String endereco) {
		this.endereco = endereco;
	}

	public String getTipoCozinha() {
		return tipoCozinha;
	}

	public void setTipoCozinha(String tipoCozinha) {
		this.tipoCozinha = tipoCozinha;
	}

	public String getHorarioFuncionamento() {
		return horarioFuncionamento;
	}

	public void setHorarioFuncionamento(String horarioFuncionamento) {
		this.horarioFuncionamento = horarioFuncionamento;
	}

	public Long getDonoUsuarioId() {
		return donoUsuarioId;
	}

	public void setDonoUsuarioId(Long donoUsuarioId) {
		this.donoUsuarioId = donoUsuarioId;
	}
}
