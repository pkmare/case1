
import utils.CurlExecutor;
import net.serenitybdd.junit5.SerenityJUnit5Extension;
import net.serenitybdd.rest.SerenityRest;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeAll;

import static io.restassured.http.ContentType.JSON;
import static org.hamcrest.Matchers.*;

import io.restassured.RestAssured;
import com.atlassian.oai.validator.restassured.OpenApiValidationFilter;

@ExtendWith(SerenityJUnit5Extension.class)
class UsersApiTest {

    static OpenApiValidationFilter openApi =
            new OpenApiValidationFilter("src/main/resources/2.yaml"); // validates request/response vs spec

    @BeforeAll
    static void setup() {
        String curlCommand = "-g -L -X GET \"https://api.getpostman.com/collections/48916836-2542110d-0e32-44e9-b467-c1e3d5eb09a5/transformations\" -H \"Content-Type: application/json\" -H \"x-api-key: PMAK-68dc329d1604ba0001b073ca-93e067dbc228f70b08eae62c87448b6a25\" | jq '.output | fromjson' > curl.exe, --ssl-no-revoke, -g, -L, -X, GET, \"https://api.getpostman.com/collections/48916836-2542110d-0e32-44e9-b467-c1e3d5eb09a5/transformations\", -H, \"Content-Type:, application/json\", -H, \"x-api-key:, PMAK-68dc329d1604ba0001b073ca-93e067dbc228f70b08eae62c87448b6a25\", |, jq, '.output, |, fromjson', >, C:\\Projects\\PostmanMigrate\\Migrate2\\src\\main\\resources\\3.json";
        CurlExecutor.executeCurlCommand(curlCommand);
        RestAssured.baseURI = System.getProperty("baseUrl", "http://localhost:8080");
    }

    @Test
    void get_users_returns_200_and_schema_valid() {
        SerenityRest.given()
                .filter(openApi)              // spec validation
                .accept(JSON)
                .when()
                .get("/user")
                .then()
                .statusCode(200)
                .body("size()", greaterThan(0));
    }

}
