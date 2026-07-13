package br.com.fiap.restaurantes.domain.model;

import java.math.BigDecimal;

import br.com.fiap.restaurantes.domain.exception.DomainException;

public class ItemCardapio {

	private Long id;
	private Long restauranteId;
	private String nome;
	private String descricao;
	private BigDecimal preco;
	private boolean apenasConsumoLocal;
	private String caminhoFoto;

	public ItemCardapio(Long restauranteId, String nome, String descricao, BigDecimal preco,
			boolean apenasConsumoLocal, String caminhoFoto) {
		setRestauranteId(restauranteId);
		setNome(nome);
		setDescricao(descricao);
		setPreco(preco);
		this.apenasConsumoLocal = apenasConsumoLocal;
		setCaminhoFoto(caminhoFoto);
	}

	public ItemCardapio(Long id, Long restauranteId, String nome, String descricao, BigDecimal preco,
			boolean apenasConsumoLocal, String caminhoFoto) {
		this(restauranteId, nome, descricao, preco, apenasConsumoLocal, caminhoFoto);
		this.id = id;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Long getRestauranteId() {
		return restauranteId;
	}

	public void setRestauranteId(Long restauranteId) {
		if (restauranteId == null) {
			throw new DomainException("Restaurante do item é obrigatório");
		}
		this.restauranteId = restauranteId;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		if (nome == null || nome.isBlank()) {
			throw new DomainException("Nome do item é obrigatório");
		}
		this.nome = nome.trim();
	}

	public String getDescricao() {
		return descricao;
	}

	public void setDescricao(String descricao) {
		if (descricao == null || descricao.isBlank()) {
			throw new DomainException("Descrição do item é obrigatória");
		}
		this.descricao = descricao.trim();
	}

	public BigDecimal getPreco() {
		return preco;
	}

	public void setPreco(BigDecimal preco) {
		if (preco == null || preco.compareTo(BigDecimal.ZERO) <= 0) {
			throw new DomainException("Preço deve ser maior que zero");
		}
		this.preco = preco;
	}

	public boolean isApenasConsumoLocal() {
		return apenasConsumoLocal;
	}

	public void setApenasConsumoLocal(boolean apenasConsumoLocal) {
		this.apenasConsumoLocal = apenasConsumoLocal;
	}

	public String getCaminhoFoto() {
		return caminhoFoto;
	}

	public void setCaminhoFoto(String caminhoFoto) {
		if (caminhoFoto == null || caminhoFoto.isBlank()) {
			throw new DomainException("Caminho da foto é obrigatório");
		}
		this.caminhoFoto = caminhoFoto.trim();
	}
}
