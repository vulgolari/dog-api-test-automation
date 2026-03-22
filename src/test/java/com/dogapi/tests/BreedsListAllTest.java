package com.dogapi.tests;

import com.dogapi.models.DogApiResponse;
import com.dogapi.utils.ApiConstants;
import com.dogapi.utils.BaseTest;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

@Epic("Dog API")
@Feature("Breeds List All - GET /breeds/list/all")
public class BreedsListAllTest extends BaseTest {

    @Test(description = "TC-BLA-01 - Deve retornar HTTP 200")
    @Story("Status Code")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Verifica que o endpoint retorna status HTTP 200 OK.")
    public void shouldReturn200() {
        given()
            .spec(requestSpec)
        .when()
            .get(ApiConstants.BREEDS_LIST_ALL)
        .then()
            .spec(responseSpec)
            .statusCode(200);

        log.info("TC-BLA-01 PASSOU: HTTP 200 recebido.");
    }

    @Test(description = "TC-BLA-02 - Campo 'status' deve ser 'success'")
    @Story("Contrato de Resposta")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verifica que o campo 'status' da resposta é 'success'.")
    public void statusFieldShouldBeSuccess() {
        given()
            .spec(requestSpec)
        .when()
            .get(ApiConstants.BREEDS_LIST_ALL)
        .then()
            .spec(responseSpec)
            .statusCode(200)
            .body("status", equalTo(ApiConstants.STATUS_SUCCESS));

        log.info("TC-BLA-02 PASSOU: status = success.");
    }

    @Test(description = "TC-BLA-03 - Campo 'message' deve estar presente e não nulo")
    @Story("Contrato de Resposta")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Garante que o campo 'message' existe na resposta e não é nulo.")
    public void messageFieldShouldBePresent() {
        given()
            .spec(requestSpec)
        .when()
            .get(ApiConstants.BREEDS_LIST_ALL)
        .then()
            .spec(responseSpec)
            .statusCode(200)
            .body("message", notNullValue());

        log.info("TC-BLA-03 PASSOU: 'message' presente.");
    }

    @Test(description = "TC-BLA-04 - 'message' deve ser um objeto (Map) com ao menos uma entrada")
    @Story("Estrutura de Dados")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verifica que 'message' é um Map com pelo menos uma raça cadastrada.")
    public void messageFieldShouldBeNonEmptyMap() {
        Response response = given()
            .spec(requestSpec)
        .when()
            .get(ApiConstants.BREEDS_LIST_ALL)
        .then()
            .spec(responseSpec)
            .statusCode(200)
            .extract().response();

        DogApiResponse.BreedsListResponse body =
                response.as(DogApiResponse.BreedsListResponse.class);

        assertThat("message não deve ser nulo", body.message, notNullValue());
        assertThat("message deve ter pelo menos 1 raça", body.message.size(), greaterThan(0));

        log.info("TC-BLA-04 PASSOU: {} raças encontradas.", body.message.size());
    }

    @Test(description = "TC-BLA-05 - Raças conhecidas devem constar na lista")
    @Story("Validação de Dados")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verifica que raças amplamente conhecidas (labrador, husky, bulldog) estão presentes.")
    public void knownBreedsShouldBePresentInList() {
        Response response = given()
            .spec(requestSpec)
        .when()
            .get(ApiConstants.BREEDS_LIST_ALL)
        .then()
            .spec(responseSpec)
            .statusCode(200)
            .extract().response();

        DogApiResponse.BreedsListResponse body =
                response.as(DogApiResponse.BreedsListResponse.class);

        SoftAssert soft = new SoftAssert();
        soft.assertTrue(body.hasBreed(ApiConstants.VALID_BREED_LABRADOR),
                "Raça 'labrador' deve existir.");
        soft.assertTrue(body.hasBreed(ApiConstants.VALID_BREED_HUSKY),
                "Raça 'husky' deve existir.");
        soft.assertTrue(body.hasBreed(ApiConstants.VALID_BREED_BULLDOG),
                "Raça 'bulldog' deve existir.");
        soft.assertAll();

        log.info("TC-BLA-05 PASSOU: raças conhecidas encontradas.");
    }

    @Test(description = "TC-BLA-06 - Sub-raças devem ser listas (inclusive vazias)")
    @Story("Estrutura de Dados")
    @Severity(SeverityLevel.NORMAL)
    @Description("Garante que os valores do mapa 'message' são listas de strings.")
    public void subBreedsShouldBeLists() {
        Response response = given()
            .spec(requestSpec)
        .when()
            .get(ApiConstants.BREEDS_LIST_ALL)
        .then()
            .spec(responseSpec)
            .statusCode(200)
            .extract().response();

        DogApiResponse.BreedsListResponse body =
                response.as(DogApiResponse.BreedsListResponse.class);

        SoftAssert soft = new SoftAssert();
        for (Map.Entry<String, List<String>> entry : body.message.entrySet()) {
            soft.assertNotNull(entry.getValue(),
                    "Sub-raças de '" + entry.getKey() + "' não devem ser nulas.");
        }
        soft.assertAll();

        log.info("TC-BLA-06 PASSOU: todas as sub-raças são listas.");
    }

    @Test(description = "TC-BLA-07 - Nenhuma chave de raça deve ser nula ou em branco")
    @Story("Qualidade de Dados")
    @Severity(SeverityLevel.NORMAL)
    @Description("Valida que os nomes de raças retornados não são strings vazias ou nulas.")
    public void breedKeysShouldNotBeBlank() {
        Response response = given()
            .spec(requestSpec)
        .when()
            .get(ApiConstants.BREEDS_LIST_ALL)
        .then()
            .spec(responseSpec)
            .statusCode(200)
            .extract().response();

        DogApiResponse.BreedsListResponse body =
                response.as(DogApiResponse.BreedsListResponse.class);

        SoftAssert soft = new SoftAssert();
        for (String key : body.message.keySet()) {
            soft.assertNotNull(key, "Chave de raça não deve ser nula.");
            soft.assertFalse(key.isBlank(), "Chave de raça não deve estar em branco.");
        }
        soft.assertAll();

        log.info("TC-BLA-07 PASSOU: nenhuma chave em branco.");
    }

    @Test(description = "TC-BLA-08 - Content-Type deve ser application/json")
    @Story("Headers HTTP")
    @Severity(SeverityLevel.MINOR)
    @Description("Verifica o cabeçalho Content-Type da resposta.")
    public void contentTypeShouldBeJson() {
        given()
            .spec(requestSpec)
        .when()
            .get(ApiConstants.BREEDS_LIST_ALL)
        .then()
            .spec(responseSpec)
            .statusCode(200)
            .contentType(containsString("application/json"));

        log.info("TC-BLA-08 PASSOU: Content-Type = application/json.");
    }

    @Test(description = "TC-BLA-09 - Tempo de resposta deve ser menor que 5 segundos")
    @Story("Performance")
    @Severity(SeverityLevel.MINOR)
    @Description("Verifica que a resposta é devolvida em menos de 5 000 ms.")
    public void responseShouldBeWithinTimeLimit() {
        given()
            .spec(requestSpec)
        .when()
            .get(ApiConstants.BREEDS_LIST_ALL)
        .then()
            .spec(responseSpec)
            .statusCode(200)
            .time(lessThan(5_000L));

        log.info("TC-BLA-09 PASSOU: resposta dentro do limite de tempo.");
    }
}
