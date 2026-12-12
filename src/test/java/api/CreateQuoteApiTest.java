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
import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;

public class CreateQuoteApiTest {

    private static final String BASE_URL = "https://test.parabola.az";
    private static final String QUOTES_ENDPOINT = "/parabola/quotes";
    private static final String BEARER_TOKEN = "61bd6934237aae3e61358902f72ee2510e9983beb8a4b511e239377840a18980";

    @BeforeClass
    public void setup() {
        RestAssured.baseURI = BASE_URL;
    }

    @Test
    public void createQuoteShouldReturn201AndCreatedFields() {
        String quoteText = "Test üçün əlavə edilən nümunə sitat mətni.";
        String author = "Test Müəllifi";
        int displayOrder = 99;
        boolean active = true;

        Map<String, Object> payload = new HashMap<>();
        payload.put("quoteText", quoteText);
        payload.put("author", author);
        payload.put("displayOrder", displayOrder);
        payload.put("active", active);

        Response response = given()
                .header("Authorization", "Bearer " + BEARER_TOKEN)
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .body(payload)
                .when()
                .post(QUOTES_ENDPOINT);

        Assert.assertEquals(
                response.getStatusCode(),
                201,
                "201 Created gözlənilirdi, gəldi: " + response.getStatusCode() + " | Body: " + response.getBody().asString()
        );

        Object id = response.jsonPath().get("id");
        Assert.assertNotNull(id, "'id' sahəsi null olmamalıdır");
        Assert.assertEquals(response.jsonPath().getString("quoteText"), quoteText, "'quoteText' uyğun gəlmədi");
        Assert.assertEquals(response.jsonPath().getString("author"), author, "'author' uyğun gəlmədi");
        Assert.assertEquals(response.jsonPath().getInt("displayOrder"), displayOrder, "'displayOrder' uyğun gəlmədi");
        Assert.assertEquals(response.jsonPath().getBoolean("active"), active, "'active' uyğun gəlmədi");
        Assert.assertNotNull(response.jsonPath().get("createdAt"), "'createdAt' sahəsi null olmamalıdır");
    }

    @Test
    public void createQuoteWithBlankFieldsShouldReturn400Or422() throws Exception {
        String blankPayload = """
                {
                  "quoteText": "",
                  "author": "",
                  "displayOrder": 99,
                  "active": true
                }
                """;

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + QUOTES_ENDPOINT))
                .header("Authorization", "Bearer " + BEARER_TOKEN)
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(blankPayload))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        int statusCode = response.statusCode();

        Assert.assertTrue(
                statusCode == 400 || statusCode == 422,
                "Boş sahələrə 400 və ya 422 gözlənilirdi, gəldi: " + statusCode + " | Body: " + response.body()
        );
    }

    @Test
    public void createQuoteWithoutTokenShouldReturn401Or403() throws Exception {
        String validPayload = """
                {
                  "quoteText": "Tokensiz sitat testi",
                  "author": "Test Müəllifi",
                  "displayOrder": 99,
                  "active": true
                }
                """;

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + QUOTES_ENDPOINT))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(validPayload))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        int statusCode = response.statusCode();

        Assert.assertTrue(
                statusCode == 401 || statusCode == 403,
                "Tokensiz POST sorğusuna 401 və ya 403 gözlənilirdi, gəldi: " + statusCode
        );
    }
}