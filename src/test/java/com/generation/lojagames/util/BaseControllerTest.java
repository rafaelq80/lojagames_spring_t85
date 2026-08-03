package com.generation.lojagames.util;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.http.HttpEntity;

import com.generation.lojagames.repository.CategoriaRepository;
import com.generation.lojagames.repository.ProdutoRepository;
import com.generation.lojagames.repository.UsuarioRepository;
import com.generation.lojagames.service.UsuarioService;

/**
 * Classe base para todos os testes de Controller.
 * Centraliza a configuração comum, a criação do usuário admin
 * e os helpers para montagem de requisições autenticadas.
 */
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@AutoConfigureTestRestTemplate
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public abstract class BaseControllerTest {

	@Autowired
	protected TestRestTemplate testRestTemplate;

	@Autowired
	protected UsuarioRepository usuarioRepository;

	@Autowired
	protected UsuarioService usuarioService;

	@Autowired
	protected CategoriaRepository categoriaRepository;

	@Autowired
	protected ProdutoRepository produtoRepository;

	// Credenciais do usuário admin para testes autenticados
	protected static final String ADMIN = "root@root.com";
	protected static final String SENHA = "rootroot";

	/**
	 * Método executado UMA VEZ antes de todos os testes da classe.
	 * Limpa o banco e cria o usuário admin necessário para autenticação.
	 */
	@BeforeAll
	public void inicializarTestes() {
		// Limpa o banco de dados para garantir ambiente limpo
		produtoRepository.deleteAll();
		categoriaRepository.deleteAll();
		usuarioRepository.deleteAll();

		// Cria o usuário admin para testes autenticados
		usuarioService.cadastrarUsuario(
			TestBuilder.criarUsuario(null, "Root", ADMIN, SENHA, null)
		);
	}

	/**
	 * Obtém um token JWT válido para o usuário admin.
	 */
	protected String obterTokenAdmin() {
		return JwtHelper.obterToken(testRestTemplate, ADMIN, SENHA);
	}

	/**
	 * Monta uma requisição autenticada (com corpo) usando o token do admin.
	 */
	protected <T> HttpEntity<T> requisicaoAutenticada(T body) {
		return JwtHelper.criarRequisicaoComToken(body, obterTokenAdmin());
	}

	/**
	 * Monta uma requisição autenticada (sem corpo) usando o token do admin.
	 */
	protected HttpEntity<Void> requisicaoAutenticada() {
		return JwtHelper.criarRequisicaoComToken(obterTokenAdmin());
	}
}