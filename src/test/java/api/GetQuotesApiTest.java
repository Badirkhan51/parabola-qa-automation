package api;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;

public class GetQuotesApiTest {

    private static final String BASE_URL = "https://test.parabola.az";
    private static final String BEARER_TOKEN = "61bd6934237aae3e61358902f72ee2510e9983beb8a4b511e239377840a18980";

    @BeforeClass
    public void setup() {
        RestAssured.baseURI = BASE_URL;
    }

    @Test
    public void getAllQuotesShouldReturn200AndList() {
        Response response = given()
                .header("Authorization", "Bearer " + BEARER_TOKEN)
                .accept(ContentType.JSON)
                .when()
                .get("/parabola/quotes");

        Assert.assertEquals(
                response.getStatusCode(),
                200,
                "200 OK gözlənilirdi, gəldi: " + response.getStatusCode() + " | Body: " + response.getBody().asString()
        );

        List<?> quotes = response.jsonPath().getList("$");
        Assert.assertNotNull(quotes, "Siyahı null olmamalıdır");
        Assert.assertTrue(quotes.size() > 0, "Sitatlar siyahısı boş olmamalıdır");

        Map<?, ?> firstQuote = (Map<?, ?>) quotes.get(0);
        Assert.assertNotNull(firstQuote.get("id"), "'id' sahəsi null olmamalıdır");
        Assert.assertNotNull(firstQuote.get("quoteText"), "'quoteText' sahəsi null olmamalıdır");
        Assert.assertNotNull(firstQuote.get("author"), "'author' sahəsi null olmamalıdır");
    }

    @Test
    public void getQuotesWithoutTokenShouldReturn401Or403() throws Exception {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/parabola/quotes"))
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        int statusCode = response.statusCode();

        Assert.assertTrue(
                statusCode == 401 || statusCode == 403,
                "401 və ya 403 gözlənilirdi, gəldi: " + statusCode + " | Body: " + response.body()
        );
    }

    @Test
    public void getQuotesWithInvalidTokenShouldReturn401Or403() throws Exception {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/parabola/quotes"))
                .header("Authorization", "Bearer invalid_token_12345")
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        int statusCode = response.statusCode();

        Assert.assertTrue(
                statusCode == 401 || statusCode == 403,
                "Etibarsız tokenə 401 və ya 403 gözlənilirdi, gəldi: " + statusCode
        );
    }
}