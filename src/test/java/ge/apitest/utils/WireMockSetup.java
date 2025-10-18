package ge.apitest.utils;

import com.github.tomakehurst.wiremock.client.WireMock;
import com.github.tomakehurst.wiremock.stubbing.StubMapping;

import static com.github.tomakehurst.wiremock.client.WireMock.*;

public class WireMockSetup {
    public static final int PORT = 8080;
    public static final String BASE_URL = "http://localhost:" + PORT;

    public static void setupStubsForDockerWireMock() {
        // Configure WireMock client to connect to Docker instance
        WireMock.configureFor("localhost", PORT);

        // Reset any existing stubs
        WireMock.reset();

        System.out.println("Configuring stubs for Docker WireMock on port " + PORT);
        setupStubs();
    }

    private static void setupStubs() {
        // Positive stub - Get all users
        stubFor(get(urlEqualTo("/users"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                    [
                        { "id": 1, "name": "Alice", "age": 30, "gender": "female" },
                        { "id": 2, "name": "Bob", "age": 25, "gender": "male" },
                        { "id": 3, "name": "George", "age": 66, "gender": "male" }
                    ]
                    """)));

        // Filter by age=30
        stubFor(get(urlPathEqualTo("/users"))
                .withQueryParam("age", equalTo("30"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                    [
                        { "id": 1, "name": "Alice", "age": 30, "gender": "female" }
                    ]
                    """)));

        // Filter by age=25
        stubFor(get(urlPathEqualTo("/users"))
                .withQueryParam("age", equalTo("25"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                    [
                        { "id": 2, "name": "Bob", "age": 25, "gender": "male" }
                    ]
                    """)));

        stubFor(get(urlPathEqualTo("/users"))
                .withQueryParam("age", equalTo("66"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                    [
                        { "id": 3, "name": "George", "age": 66, "gender": "male" }
                    ]
                    """)));

        // Filter by gender=male
        stubFor(get(urlPathEqualTo("/users"))
                .withQueryParam("gender", equalTo("male"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                    [
                        { "id": 2, "name": "Bob", "age": 25, "gender": "male" }
                    ]
                    """)));

        // Filter by gender=female
        stubFor(get(urlPathEqualTo("/users"))
                .withQueryParam("gender", equalTo("female"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                    [
                        { "id": 1, "name": "Alice", "age": 30, "gender": "female" }
                    ]
                    """)));

        // Negative stub - Invalid age (negative number)
        stubFor(get(urlPathEqualTo("/users"))
                .withQueryParam("age", equalTo("-1").or(equalTo("0")))
                .willReturn(aResponse()
                        .withStatus(400)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"error\": \"Bad Request\", \"message\": \"Invalid age parameter\"}")));

        // Negative stub - Invalid gender
        stubFor(get(urlPathEqualTo("/users"))
                .withQueryParam("gender", equalTo("unknown"))
                .willReturn(aResponse()
                        .withStatus(422)
                        .withHeader("Content-Type", "application/json")
                        .withBody("[]")));

        System.out.println("WireMock stubs configured successfully");
    }

    public static void setUpErroneousGetUsersStub() {
        // Negative stub - Internal Server Error
        stubFor(get(urlEqualTo("/users"))
                .willReturn(aResponse()
                        .withStatus(500)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"error\": \"Internal Server Error\"}")));
    }

    public static void restoreGetUsersStub() {
        // Positive stub - Get all users
        stubFor(get(urlEqualTo("/users"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                    [
                        { "id": 1, "name": "Alice", "age": 30, "gender": "female" },
                        { "id": 2, "name": "Bob", "age": 25, "gender": "male" }
                    ]
                    """)));
    }
}