package com.algaworks.algafood;

import com.algaworks.algafood.domain.exception.EntidadeNaoEncontradaException;
import com.algaworks.algafood.domain.model.Cozinha;
import com.algaworks.algafood.domain.model.Restaurante;
import com.algaworks.algafood.domain.repository.CozinhaRepository;
import com.algaworks.algafood.domain.repository.RestauranteRepository;
import com.algaworks.algafood.domain.service.CadastroRestauranteService;
import com.algaworks.algafood.util.DatabaseCleaner;
import com.algaworks.algafood.util.ResourceUtils;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.TestPropertySource;

import javax.validation.ConstraintViolationException;
import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.core.IsEqual.equalTo;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource("/application-test.properties")
public class CadastroRestauranteIT {

    private static final String VIOLACAO_DE_REGRA_DE_NEGOCIO_PROBLEM_TYPE = "Violação de regra de negócio";
    private static final String DADOS_INVALIDOS_PROBLEM_TITLE = "Dados inválidos";
    private static final int RESTAURANTE_ID_INEXISTENTE = 100;

    @LocalServerPort
    private int port;

    @Autowired
    private DatabaseCleaner databaseCleaner;

    @Autowired
    private CozinhaRepository cozinhaRepository;

    @Autowired
    private RestauranteRepository restauranteRepository;

    @Autowired
    private CadastroRestauranteService cadastroRestaurante;

    private String jsonRestauranteCorreto;
    private String jsonRestauranteComCozinhaInexistente;
    private String jsonRestauranteSemCozinha;
    private String jsonRestauranteSemFrete;
    private Restaurante burgerTopRestaurante;
    private int quantidadeRestaurantes;

    @BeforeEach
    public void setUp() {
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
        RestAssured.port = port;
        RestAssured.basePath = "/restaurantes";

        jsonRestauranteCorreto = ResourceUtils.getContentFromResource(
                "/json/correto/restaurante-mexican.json");

        jsonRestauranteComCozinhaInexistente = ResourceUtils.getContentFromResource(
                "/json/incorreto/restaurante-mexican-com-cozinha-inexistente.json");

        jsonRestauranteSemCozinha = ResourceUtils.getContentFromResource(
                "/json/incorreto/restaurante-mexican-sem-cozinha.json");

        jsonRestauranteSemFrete = ResourceUtils.getContentFromResource(
                "/json/incorreto/restaurante-mexican-sem-frete.json");

        databaseCleaner.clearTables();
        prepararDados();
    }

    @Test
    public void deveRetornarStatus200_QuandoConsultarRestaurantes() {
        RestAssured.given()
                    .accept(ContentType.JSON)
                .when()
                    .get()
                .then()
                    .statusCode(HttpStatus.OK.value());
    }

    @Test
    public void deveRetornarQuantidadeCorretaDeRestaurantes_QuandoConsultarRestaurantes() {
        RestAssured.given()
                    .accept(ContentType.JSON)
                .when()
                    .get()
                .then()
                    .body("", Matchers.hasSize(quantidadeRestaurantes));
    }

    @Test
    public void deveRetornarStatus201_QuandoCadastrarRestaurante() {
        RestAssured.given()
                    .body(jsonRestauranteCorreto)
                    .contentType(ContentType.JSON)
                    .accept(ContentType.JSON)
                .when()
                    .post()
                .then()
                    .statusCode(HttpStatus.CREATED.value());
    }

    @Test
    public void deveRetornarStatus400_QuandoCadastrarRestauranteSemTaxaFrete() {
        RestAssured.given()
                .body(jsonRestauranteSemFrete)
                    .contentType(ContentType.JSON)
                    .accept(ContentType.JSON)
                .when()
                    .post()
                .then()
                    .statusCode(HttpStatus.BAD_REQUEST.value())
                    .body("title", equalTo(DADOS_INVALIDOS_PROBLEM_TITLE));
    }

    @Test
    public void deveRetornarStatus400_QuandoCadastrarRestauranteSemCozinha() {
        RestAssured.given()
                    .body(jsonRestauranteSemCozinha)
                    .contentType(ContentType.JSON)
                    .accept(ContentType.JSON)
                .when()
                    .post()
                .then()
                    .statusCode(HttpStatus.BAD_REQUEST.value())
                    .body("title", equalTo(DADOS_INVALIDOS_PROBLEM_TITLE));
    }

    @Test
    public void deveRetornarStatus400_QuandoCadastrarRestauranteComCozinhaInexistente() {
        RestAssured.given()
                    .body(jsonRestauranteComCozinhaInexistente)
                    .contentType(ContentType.JSON)
                    .accept(ContentType.JSON)
                .when()
                    .post()
                .then()
                    .statusCode(HttpStatus.BAD_REQUEST.value())
                    .body("title", equalTo(VIOLACAO_DE_REGRA_DE_NEGOCIO_PROBLEM_TYPE));
    }

    @Test
    public void deveRetornarStatus404_QuandoConsultarRestauranteInexistente() {
        RestAssured.given()
                    .pathParam("restauranteId", RESTAURANTE_ID_INEXISTENTE)
                    .accept(ContentType.JSON)
                .when()
                    .get("/{restauranteId}")
                .then()
                    .statusCode(HttpStatus.NOT_FOUND.value());
    }

    @Test
    public void deveRetornarRespostaEStatusCorretos_QuandoConsultarRestauranteExistente() {
        RestAssured.given()
                    .pathParam("restauranteId", burgerTopRestaurante.getId())
                    .accept(ContentType.JSON)
                .when()
                    .get("/{restauranteId}")
                .then()
                    .statusCode(HttpStatus.OK.value())
                    .body("nome", equalTo(burgerTopRestaurante.getNome()));
    }

    @Test
    public void deveAtribuirId_QuandoCadastrarRestauranteComDadosCorretos() {
        Cozinha cozinha = new Cozinha();
        cozinha.setId(1L);

        Restaurante novoRestaurante = new Restaurante();
        novoRestaurante.setNome("Odair Auto Peças");
        novoRestaurante.setTaxaFrete(new BigDecimal(10));
        novoRestaurante.setCozinha(cozinha);

        novoRestaurante = cadastroRestaurante.salvar(novoRestaurante);

        assertThat(novoRestaurante).isNotNull();
        assertThat(novoRestaurante.getId()).isNotNull();
    }

    @Test
    public void deveFalhar_QuandoCadastrarRestauranteComTaxaFreteInvalida() {
        Cozinha cozinha = new Cozinha();
        cozinha.setId(1L);

        Restaurante novoRestaurante = new Restaurante();
        novoRestaurante.setNome("Balizas Bars");
        novoRestaurante.setTaxaFrete(new BigDecimal(-20));
        novoRestaurante.setCozinha(cozinha);

        ConstraintViolationException erroEsperado = assertThrows(ConstraintViolationException.class, () -> {
           cadastroRestaurante.salvar(novoRestaurante);
        });

        assertThat(erroEsperado).isNotNull();
    }

    @Test
    public void deveFalhar_QuandoBuscarRestauranteInexistente() {
        Restaurante restaurante = new Restaurante();
        restaurante.setId(999L);

        EntidadeNaoEncontradaException erroEsperado = assertThrows(EntidadeNaoEncontradaException.class, () -> {
            cadastroRestaurante.buscarOuFalhar(restaurante.getId());
        });

        assertThat(erroEsperado).isNotNull();
    }

    private void prepararDados() {
        Cozinha cozinhaBrasileira = new Cozinha();
        cozinhaBrasileira.setNome("Brasileira");
        cozinhaRepository.save(cozinhaBrasileira);

        Cozinha cozinhaAmericana = new Cozinha();
        cozinhaAmericana.setNome("Americana");
        cozinhaRepository.save(cozinhaAmericana);

        burgerTopRestaurante = new Restaurante();
        burgerTopRestaurante.setNome("Burger Top");
        burgerTopRestaurante.setTaxaFrete(new BigDecimal(10));
        burgerTopRestaurante.setCozinha(cozinhaAmericana);
        restauranteRepository.save(burgerTopRestaurante);

        Restaurante comidaMineiraRestaurante = new Restaurante();
        comidaMineiraRestaurante.setNome("Comida Mineira");
        comidaMineiraRestaurante.setTaxaFrete(new BigDecimal(10));
        comidaMineiraRestaurante.setCozinha(cozinhaBrasileira);
        restauranteRepository.save(comidaMineiraRestaurante);

        quantidadeRestaurantes = (int) restauranteRepository.count();
    }

}