package com.example.cart;

import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.config.JsonConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.http.ContentType;
import io.restassured.path.json.config.JsonPathConfig;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.BeforeAll;

/**
 * Shared RestAssured setup.
 * Base URL comes from -Dapi.baseUrl so CI can point at any environment.
 */
abstract class BaseApiTest {

    @BeforeAll
    static void configureRestAssured() {
        RestAssured.baseURI = System.getProperty("api.baseUrl", "http://localhost:8080");
        RestAssured.config = RestAssuredConfig.config()
                // Stage 3 finding: money values must be compared as BigDecimal, not float/double
                .jsonConfig(JsonConfig.jsonConfig()
                        .numberReturnType(JsonPathConfig.NumberReturnType.BIG_DECIMAL));
        // Stage 4: full request/response in the log only when a test fails
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }

    static RequestSpecification asBuyer(CartTestData.Buyer buyer) {
        return new RequestSpecBuilder()
                .setContentType(ContentType.JSON)
                .addHeader("Authorization", "Bearer " + buyer.token())
                .build();
    }
}
