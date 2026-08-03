package com.generation.lojagames.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.generation.lojagames.model.Produto;
import com.generation.lojagames.repository.CategoriaRepository;
import com.generation.lojagames.repository.ProdutoRepository;

@Service
public class ProdutoService {

	@Autowired
	private ProdutoRepository produtoRepository;

	@Autowired
	private CategoriaRepository categoriaRepository;

	public List<Produto> getAll() {
		return produtoRepository.findAll();
	}

	public Optional<Produto> getById(Long id) {
		return produtoRepository.findById(id);
	}

	public List<Produto> getByNome(String nome) {
		return produtoRepository.findAllByNomeContainingIgnoreCase(nome);
	}

	public Optional<Produto> postProduto(Produto produto) {

		produto.setId(null);

		if (!categoriaRepository.existsById(produto.getCategoria().getId())) {
			return Optional.empty();
		}

		return Optional.of(produtoRepository.save(produto));
	}

	public Optional<Produto> putProduto(Produto produto) {

		if (!produtoRepository.existsById(produto.getId())) {
			return Optional.empty();
		}

		if (!categoriaRepository.existsById(produto.getCategoria().getId())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Categoria inválida!");
		}

		return Optional.of(produtoRepository.save(produto));
	}

	public boolean deleteProduto(Long id) {

		if (!produtoRepository.existsById(id)) {
			return false;
		}

		produtoRepository.deleteById(id);

		return true;
	}

	// Consulta pelo preço maior do que o preço digitado em ordem crescente

	public List<Produto> getAllPrecoMaiorQue(BigDecimal preco) {
		return produtoRepository.findAllByPrecoGreaterThanOrderByPreco(preco);
	}

	// Consulta pelo preço menor do que o preço digitado em ordem decrescente

	public List<Produto> getAllPrecoMenorQue(BigDecimal preco) {
		return produtoRepository.findAllByPrecoLessThanOrderByPrecoDesc(preco);
	}

	// Soma 1 no atributo curtidas do produto e persiste o novo valor no banco de
	// dados

	public Optional<Produto> curtir(Long id) {

		return produtoRepository.findById(id).map(produto -> {

			produto.setCurtidas(produto.getCurtidas() + 1);

			return produtoRepository.save(produto);
		});
	}

}