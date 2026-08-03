package com.generation.lojagames.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.Optional;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.generation.lojagames.model.Usuario;
import com.generation.lojagames.util.BaseControllerTest;
import com.generation.lojagames.util.JwtHelper;
import com.generation.lojagames.util.TestBuilder;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("Testes - Usuario Controller")
public class UsuarioControllerTest extends BaseControllerTest {

	private static final String BASE_URL = "/usuarios";

	private String token;

	/**
	 * A limpeza do banco e a criação do usuário admin já ocorrem em
	 * inicializarTestes() (BeforeAll da superclasse, executado
	 * automaticamente antes deste método). Aqui só obtemos o token
	 * que será reutilizado nos testes autenticados.
	 */
	@BeforeAll
	void inicio() {
		token = obterTokenAdmin();
	}

	@Test
	@Order(1)
	@DisplayName("01 - Deve Cadastrar um novo usuário com sucesso")
	void deveCadastrarUsuario() {
		// Given
		Usuario usuario = TestBuilder.criarUsuario(null, "Gabrielle Guimarães", "gabrielle@email.com.br", "gabi1234", null);

		// When
		HttpEntity<Usuario> requisicao = new HttpEntity<Usuario>(usuario);
		ResponseEntity<Usuario> resposta = testRestTemplate.exchange(BASE_URL + "/cadastrar", HttpMethod.POST,
				requisicao, Usuario.class);

		// Then
		assertEquals(HttpStatus.CREATED, resposta.getStatusCode());
		assertNotNull(resposta.getBody());
	}

	@Test
	@Order(2)
	@DisplayName("02 - Não Deve Cadastrar usuário duplicado")
	void naoDeveCadastrarUsuarioDuplicado() {
		// Given
		Usuario usuario = TestBuilder.criarUsuario(null, "Luiza Guimarães", "luiza@email.com.br", "luiza1234", null);
		usuarioService.cadastrarUsuario(usuario);

		// When
		HttpEntity<Usuario> requisicao = new HttpEntity<Usuario>(usuario);
		ResponseEntity<Usuario> resposta = testRestTemplate.exchange(BASE_URL + "/cadastrar", HttpMethod.POST,
				requisicao, Usuario.class);

		// Then
		assertEquals(HttpStatus.BAD_REQUEST, resposta.getStatusCode());
		assertNull(resposta.getBody());
	}

	@Test
	@Order(3)
	@DisplayName("03 - Deve Atualizar os dados do usuário com sucesso")
	void deveAtualizarUsuario() {
		// Given

		// Cria o objeto da Classe Usuario
		Usuario usuario = TestBuilder.criarUsuario(null, "Daniel", "daniel@email.com.br", "daniel1234", null);

		// Cadastra o usuário e recupera o Id gerado
		Optional<Usuario> usuarioCadastrado = usuarioService.cadastrarUsuario(usuario);

		// Cria o objeto da Classe Usuario com os dados atualizados
		Usuario usuarioUpdate = TestBuilder.criarUsuario(usuarioCadastrado.get().getId(), "Daniel Araujo",
				"daniel_araujo@email.com.br", "abcd1234", null);

		// When

		// Cria a Requisição com Token (Cabeçalho com Token + Body com o objeto usuarioUpdate)
		HttpEntity<Usuario> requisicaoComToken = JwtHelper.criarRequisicaoComToken(usuarioUpdate, token);

		// Envia a Requisição
		ResponseEntity<Usuario> resposta = testRestTemplate
				.exchange(BASE_URL + "/atualizar",
				HttpMethod.PUT, requisicaoComToken, Usuario.class);

		// Then
		assertEquals(HttpStatus.OK, resposta.getStatusCode());
		assertNotNull(resposta.getBody());
	}

	@Test
	@Order(4)
	@DisplayName("04 - Deve Listar todos os usuários")
	void deveListarTodosUsuarios() {

		// Given
		usuarioService.cadastrarUsuario(TestBuilder.criarUsuario(null, "Kaue Dota", "kaue@email.com.br", "kaue1234", null));
		usuarioService.cadastrarUsuario(
				TestBuilder.criarUsuario(null, "Edson Nascimento", "edson@email.com.br", "edson1234", null));

		// When

		// Cria a Requisição com Token (Cabeçalho com Token + Body Vazio)
		HttpEntity<Void> requisicaoComToken = JwtHelper.criarRequisicaoComToken(token);

		// Envia a Requisição
		ResponseEntity<Usuario[]> resposta = testRestTemplate.exchange(BASE_URL + "/all", HttpMethod.GET,
				requisicaoComToken, Usuario[].class);

		// Then
		assertEquals(HttpStatus.OK, resposta.getStatusCode());
		assertNotNull(resposta.getBody());
	}

	@Test
	@Order(5)
	@DisplayName("05 - Deve buscar um usuário por ID")
	void deveBuscarUsuarioPorId() {
		// Given
		Optional<Usuario> usuario = usuarioService.cadastrarUsuario(
				TestBuilder.criarUsuario(null, "Fabiana Moraes",
						"fabi_moraes@email.com.br", "12345678", null)
		);

		// When

		// Cria a Requisição com Token (Cabeçalho com Token + Body Vazio)
		HttpEntity<Void> requisicaoComToken = JwtHelper.criarRequisicaoComToken(token);

		// Envia a Requisição
		ResponseEntity<Usuario> resposta = testRestTemplate.exchange(
		        BASE_URL + "/" + usuario.get().getId(),
		        HttpMethod.GET, requisicaoComToken, Usuario.class);

		// Then
		assertEquals(HttpStatus.OK, resposta.getStatusCode());
		assertNotNull(resposta.getBody());
		assertEquals("Fabiana Moraes", resposta.getBody().getNome());
	}
}