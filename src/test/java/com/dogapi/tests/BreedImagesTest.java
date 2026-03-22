package com.dogapi.tests;

import com.dogapi.utils.ApiConstants;
import com.dogapi.utils.BaseTest;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import java.util.List;

import static io.restassured.RestAssured.given;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

@Epic("Dog API")
@Feature("Breed Images - GET /breed/{breed}/images")
public class BreedImagesTest extends BaseTest {

    @DataProvider(name = "validBreeds")
    public Object[][] validBreeds() {
        return new Object[][] {
            { ApiConstants.VALID_BREED_LABRADOR },
            { ApiConstants.VALID_BREED_HUSKY },
            { ApiConstants.VALID_BREED_BULLDOG }
        };
    }

    @Test(description = "TC-BRI-01 - HTTP 200 para raça válida (labrador)")
    @Story("Status Code")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Verifica que a requisição com raça válida retorna HTTP 200.")
    public void shouldReturn200ForValidBreed() {
        given()
            .spec(requestSpec)
            .pathParam("breed", ApiConstants.VALID_BREED_LABRADOR)
        .when()
            .get(ApiConstants.BREED_IMAGES)
        .then()
            .spec(responseSpec)
            .statusCode(200);

        log.info("TC-BRI-01 PASSOU: HTTP 200 para breed={}.", ApiConstants.VALID_BREED_LABRADOR);
    }

    @Test(description = "TC-BRI-02 - Campo 'status' deve ser 'success'")
    @Story("Contrato de Resposta")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verifica que o campo 'status' é 'success' para raça válida.")
    public void statusShouldBeSuccess() {
        given()
            .spec(requestSpec)
            .pathParam("breed", ApiConstants.VALID_BREED_HUSKY)
        .when()
            .get(ApiConstants.BREED_IMAGES)
        .then()
            .spec(responseSpec)
            .statusCode(200)
            .body("status", equalTo(ApiConstants.STATUS_SUCCESS));

        log.info("TC-BRI-02 PASSOU: status = success.");
    }

    @Test(description = "TC-BRI-03 - 'message' deve ser lista não vazia")
    @Story("Estrutura de Dados")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Garante que 'message' é uma lista com pelo menos uma URL de imagem.")
    public void messageShouldBeNonEmptyList() {
        Response response = given()
            .spec(requestSpec)
            .pathParam("breed", ApiConstants.VALID_BREED_LABRADOR)
        .when()
            .get(ApiConstants.BREED_IMAGES)
        .then()
            .spec(responseSpec)
            .statusCode(200)
            .extract().response();

        List<String> images = response.jsonPath().getList("message", String.class);

        assertThat("Lista de imagens não deve ser nula", images, notNullValue());
        assertThat("Lista de imagens deve ter ao menos 1 item", images.size(), greaterThan(0));

        log.info("TC-BRI-03 PASSOU: {} imagens retornadas para {}.",
                images.size(), ApiConstants.VALID_BREED_LABRADOR);
    }

    @Test(description = "TC-BRI-04 - URLs de imagens devem ter extensão válida")
    @Story("Qualidade de Dados")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verifica que todas as URLs terminam com .jpg, .jpeg, .png ou .gif.")
    public void imageUrlsShouldHaveValidExtension() {
        Response response = given()
            .spec(requestSpec)
            .pathParam("breed", ApiConstants.VALID_BREED_LABRADOR)
        .when()
            .get(ApiConstants.BREED_IMAGES)
        .then()
            .spec(responseSpec)
            .statusCode(200)
            .extract().response();

        List<String> images = response.jsonPath().getList("message", String.class);

        SoftAssert soft = new SoftAssert();
        for (String url : images) {
            String lower = url.toLowerCase();
            boolean validExt = lower.endsWith(".jpg")
                    || lower.endsWith(".jpeg")
                    || lower.endsWith(".png")
                    || lower.endsWith(".gif");
            soft.assertTrue(validExt, "URL deve ter extensão de imagem válida: " + url);
        }
        soft.assertAll();

        log.info("TC-BRI-04 PASSOU: todas as {} URLs têm extensões válidas.", images.size());
    }

    @Test(description = "TC-BRI-05 - URLs devem pertencer ao domínio images.dog.ceo")
    @Story("Qualidade de Dados")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verifica que todas as imagens são hospedadas em images.dog.ceo.")
    public void imageUrlsShouldBelongToExpectedDomain() {
        Response response = given()
            .spec(requestSpec)
            .pathParam("breed", ApiConstants.VALID_BREED_LABRADOR)
        .when()
            .get(ApiConstants.BREED_IMAGES)
        .then()
            .spec(responseSpec)
            .statusCode(200)
            .extract().response();

        List<String> images = response.jsonPath().getList("message", String.class);

        SoftAssert soft = new SoftAssert();
        for (String url : images) {
            soft.assertTrue(url.contains("images.dog.ceo"),
                    "URL deve conter 'images.dog.ceo': " + url);
        }
        soft.assertAll();

        log.info("TC-BRI-05 PASSOU: todas as URLs pertencem ao domínio images.dog.ceo.");
    }

    @Test(
        dataProvider = "validBreeds",
        description = "TC-BRI-06 - Raças válidas devem retornar imagens (data-driven)"
    )
    @Story("Data-Driven")
    @Severity(SeverityLevel.NORMAL)
    @Description("Testa múltiplas raças válidas e verifica que todas retornam imagens.")
    public void validBreedsShouldReturnImages(String breed) {
        Response response = given()
            .spec(requestSpec)
            .pathParam("breed", breed)
        .when()
            .get(ApiConstants.BREED_IMAGES)
        .then()
            .spec(responseSpec)
            .statusCode(200)
            .body("status", equalTo(ApiConstants.STATUS_SUCCESS))
            .extract().response();

        List<String> images = response.jsonPath().getList("message", String.class);
        assertThat("Raça " + breed + " deve ter ao menos 1 imagem", images.size(), greaterThan(0));

        log.info("TC-BRI-06 PASSOU: breed={} retornou {} imagem(ns).", breed, images.size());
    }

    @Test(description = "TC-BRI-07 - Raça inválida deve retornar HTTP 404")
    @Story("Cenários de Erro")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verifica que a API retorna 404 para uma raça inexistente.")
    public void invalidBreedShouldReturn404() {
        given()
            .spec(requestSpec)
            .pathParam("breed", ApiConstants.INVALID_BREED)
        .when()
            .get(ApiConstants.BREED_IMAGES)
        .then()
            .statusCode(404);

        log.info("TC-BRI-07 PASSOU: HTTP 404 recebido para raça inválida.");
    }

    @Test(description = "TC-BRI-08 - Raça inválida deve retornar corpo de erro")
    @Story("Cenários de Erro")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verifica que a resposta de erro contém campos 'status' e 'message'.")
    public void invalidBreedShouldReturnErrorBody() {
        given()
            .spec(requestSpec)
            .pathParam("breed", ApiConstants.INVALID_BREED)
        .when()
            .get(ApiConstants.BREED_IMAGES)
        .then()
            .statusCode(404)
            .body("status", not(emptyOrNullString()))
            .body("message", not(emptyOrNullString()));

        log.info("TC-BRI-08 PASSOU: corpo de erro retornado corretamente.");
    }

    @Test(description = "TC-BRI-09 - Nome de raça em maiúsculas deve retornar 404 (API é case-sensitive)")
    @Story("Cenários de Erro")
    @Severity(SeverityLevel.MINOR)
    @Description("Verifica que a API diferencia maiúsculas de minúsculas nos nomes de raças.")
    public void breedNameInUpperCaseShouldReturn404() {
        given()
            .spec(requestSpec)
            .pathParam("breed", ApiConstants.VALID_BREED_LABRADOR.toUpperCase())
        .when()
            .get(ApiConstants.BREED_IMAGES)
        .then()
            .statusCode(404);

        log.info("TC-BRI-09 PASSOU: API é case-sensitive para nomes de raças.");
    }
}
