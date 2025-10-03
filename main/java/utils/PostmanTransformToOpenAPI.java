package utils;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public class PostmanTransformToOpenAPI {

    private static final String URL =
            "https://api.getpostman.com/collections/48916836-2542110d-0e32-44e9-b467-c1e3d5eb09a5/transformations";

    public static void main(String[] args) throws IOException, InterruptedException {
        // Prefer env var so you don't hardcode secrets
        String apiKey = System.getenv().getOrDefault(
                "POSTMAN_API_KEY",
                "PMAK-68dc329d1604ba0001b073ca-93e067dbc228f70b08eae62c87448b6a25" // fallback if you insist
        );

        HttpClient client = HttpClient.newHttpClient();

        HttpRequest request = HttpRequest.newBuilder(URI.create(URL))
                .GET()
                .header("Content-Type", "application/json")
                .header("x-api-key", apiKey)
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() / 100 != 2) {
            throw new RuntimeException("HTTP " + response.statusCode() + ": " + response.body());
        }

        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(response.body());

        JsonNode outputNode = root.get("output");
        if (outputNode == null || outputNode.isNull()) {
            throw new IllegalStateException("No 'output' field in response");
        }

        // In the Postman API, 'output' is typically a JSON STRING that contains the OpenAPI JSON.
        // If it's already an object, handle that too.
        String outputJsonString;

        if (outputNode != null && outputNode.isTextual()) {
            outputJsonString = outputNode.asText();
        } else {
            outputJsonString = mapper.writeValueAsString(outputNode);
        }


        JsonNode openapi = mapper.readTree(outputJsonString);

        Path out = Path.of("my_openapi.json");
        Files.writeString(out, mapper.writerWithDefaultPrettyPrinter().writeValueAsString(openapi));

        System.out.println("Wrote " + out.toAbsolutePath());
    }
}