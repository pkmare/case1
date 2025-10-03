

import net.serenitybdd.junit5.SerenityJUnit5Extension;
import net.serenitybdd.rest.SerenityRest;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.extension.ExtendWith;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.hamcrest.Matchers.*;

@ExtendWith(SerenityJUnit5Extension.class)
class PostmanTransformDownloadTest {

    @Test
    void download_and_write_openapi() throws Exception {
        String apiKey = System.getenv().getOrDefault(
                "POSTMAN_API_KEY",
                "PMAK-68dc329d1604ba0001b073ca-93e067dbc228f70b08eae62c87448b6a25"
        );

        String body =
                SerenityRest.given()
                        .header("Content-Type", "application/json")
                        .header("x-api-key", apiKey)
                        .when()
                        .get("https://api.getpostman.com/collections/48916836-2542110d-0e32-44e9-b467-c1e3d5eb09a5/transformations")
                        .then()
                        .statusCode(200)
                        .body("output", notNullValue())
                        .extract().asString();

        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(body);
        JsonNode outputNode = root.get("output");

        String outputJsonString;

        if (outputNode != null && outputNode.isTextual()) {
            outputJsonString = outputNode.asText();
        } else {
            outputJsonString = mapper.writeValueAsString(outputNode);
        }

        JsonNode openapi = mapper.readTree(outputJsonString);

        Path out = Path.of("my_openapi.json");
        Files.writeString(out, mapper.writerWithDefaultPrettyPrinter().writeValueAsString(openapi));
    }
}

