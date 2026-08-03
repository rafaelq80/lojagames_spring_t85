package com.generation.lojagames;

import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

import com.generation.lojagames.controller.CategoriaControllerTest;
import com.generation.lojagames.controller.ProdutoControllerTest;
import com.generation.lojagames.controller.UsuarioControllerTest;
 
@Suite
@SelectClasses({
	CategoriaControllerTest.class,
	ProdutoControllerTest.class,
	UsuarioControllerTest.class
})
public class ControllerTestSuite {
}