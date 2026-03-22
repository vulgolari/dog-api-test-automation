package com.dogapi.tests;

import com.dogapi.utils.ApiConstants;
import com.dogapi.utils.BaseTest;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import java.util.HashSet;
import java.util.Set;

import static io.restassured.RestAssured.given;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

@Epic("Dog API")
@Feature("Random Image - GET /breeds/image/random")
public class RandomImageTest extends BaseTest {

    @Test(description = "TC-RND-01 - Deve retornar HTTP 200")
    @Story("Status Code")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Verifica que o endpoint retorna status HTTP 200 OK.")
    public void shouldReturn200() {
        given()
            .spec(requestSpec)
        .when()
            .get(ApiConstants.BREEDS_IMAGE_RANDOM)
        .then()
            .spec(responseSpec)
            .statusCode(200);

        log.info("TC-RND-01 PASSOU: HTTP 200 recebido.");
    }

    @Test(description = "TC-RND-02 - Campo 'status' deve ser 'success'")
    @Story("Contrato de Resposta")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verifica que o campo 'status' é 'success'.")
    public void statusShouldBeSuccess() {
        given()
            .spec(requestSpec)
        .when()
            .get(ApiConstants.BREEDS_IMAGE_RANDOM)
        .then()
            .spec(responseSpec)
            .statusCode(200)
            .body("status", equalTo(ApiConstants.STATUS_SUCCESS));

        log.info("TC-RND-02 PASSOU: status = success.");
    }

    @Test(description = "TC-RND-03 - Campo 'message' deve ser uma URL não vazia")
    @Story("Contrato de Resposta")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verifica que 'message' é uma string não vazia contendo uma URL.")
    public void messageShouldBeNonEmptyString() {
        given()
            .spec(requestSpec)
        .when()
            .get(ApiConstants.BREEDS_IMAGE_RANDOM)
        .then()
            .spec(responseSpec)
            .statusCode(200)
            .body("message", not(emptyOrNullString()))
            .body("message", startsWith("https://"));

        log.info("TC-RND-03 PASSOU: 'message' é URL válida.");
    }

    @Test(description = "TC-RND-04 - URL deve pertencer ao domínio images.dog.ceo")
    @Story("Qualidade de Dados")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verifica que a URL retornada é do domínio images.dog.ceo.")
    public void urlShouldBelongToExpectedDomain() {
        Response response = given()
            .spec(requestSpec)
        .when()
            .get(ApiConstants.BREEDS_IMAGE_RANDOM)
        .then()
            .spec(responseSpec)
            .statusCode(200)
            .extract().response();

        String imageUrl = response.jsonPath().getString("message");
        assertThat("URL deve conter 'images.dog.ceo'",
                imageUrl, containsString("images.dog.ceo"));

        log.info("TC-RND-04 PASSOU: URL={}", imageUrl);
    }

    @Test(description = "TC-RND-05 - URL deve ter extensão de imagem válida")
    @Story("Qualidade de Dados")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verifica que a URL termina com .jpg, .jpeg, .png ou .gif.")
    public void urlShouldHaveValidImageExtension() {
        Response response = given()
            .spec(requestSpec)
        .when()
            .get(ApiConstants.BREEDS_IMAGE_RANDOM)
        .then()
            .spec(responseSpec)
            .statusCode(200)
            .extract().response();

        String imageUrl = response.jsonPath().getString("message").toLowerCase();
        boolean validExt = imageUrl.endsWith(".jpg")
                || imageUrl.endsWith(".jpeg")
                || imageUrl.endsWith(".png")
                || imageUrl.endsWith(".gif");

        assertThat("URL deve ter extensão de imagem válida: " + imageUrl, validExt, is(true));

        log.info("TC-RND-05 PASSOU: extensão válida na URL={}", imageUrl);
    }

    @Test(description = "TC-RND-06 - Múltiplas chamadas devem retornar URLs (comportamento aleatório)")
    @Story("Aleatoriedade")
    @Severity(SeverityLevel.NORMAL)
    @Description("Realiza 5 chamadas e verifica que todas retornam URLs válidas. "
               + "Também mede a diversidade (pelo menos 2 URLs distintas esperadas).")
    public void multipleCallsShouldReturnValidUrls() {
        int calls = 5;
        Set<String> urls = new HashSet<>();

        for (int i = 0; i < calls; i++) {
            Response response = given()
                .spec(requestSpec)
            .when()
                .get(ApiConstants.BREEDS_IMAGE_RANDOM)
            .then()
                .spec(responseSpec)
                .statusCode(200)
                .extract().response();

            String url = response.jsonPath().getString("message");
            assertThat("Cada chamada deve retornar URL não vazia", url, not(emptyOrNullString()));
            urls.add(url);
        }

        assertThat("Deveria haver pelo menos 2 URLs distintas entre " + calls + " chamadas",
                urls.size(), greaterThanOrEqualTo(2));

        log.info("TC-RND-06 PASSOU: {} URLs distintas em {} chamadas.", urls.size(), calls);
    }

    @Test(description = "TC-RND-07 - Content-Type deve ser application/json")
    @Story("Headers HTTP")
    @Severity(SeverityLevel.MINOR)
    @Description("Verifica o cabeçalho Content-Type da resposta.")
    public void contentTypeShouldBeJson() {
        given()
            .spec(requestSpec)
        .when()
            .get(ApiConstants.BREEDS_IMAGE_RANDOM)
        .then()
            .spec(responseSpec)
            .statusCode(200)
            .contentType(containsString("application/json"));

        log.info("TC-RND-07 PASSOU: Content-Type = application/json.");
    }

    @Test(description = "TC-RND-08 - Tempo de resposta deve ser menor que 5 segundos")
    @Story("Performance")
    @Severity(SeverityLevel.MINOR)
    @Description("Verifica que a resposta é devolvida em menos de 5 000 ms.")
    public void responseShouldBeWithinTimeLimit() {
        given()
            .spec(requestSpec)
        .when()
            .get(ApiConstants.BREEDS_IMAGE_RANDOM)
        .then()
            .spec(responseSpec)
            .statusCode(200)
            .time(lessThan(5_000L));

        log.info("TC-RND-08 PASSOU: resposta dentro do limite de tempo.");
    }
}
