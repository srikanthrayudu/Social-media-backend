package com.pm.apigateway.docs;

import io.swagger.v3.oas.models.media.IntegerSchema;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.media.StringSchema;

/**
 * OpenAPI schema helper for common gateway error responses.
 */
public final class GatewayError {
    private GatewayError() {}

    public static Schema<?> openapiSchema() {
        return new Schema<>()
                .type("object")
                .addProperties("status", new IntegerSchema().example(401))
                .addProperties("error", new StringSchema().example("Unauthorized"))
                .addProperties("message", new StringSchema().example("Missing or invalid token"))
                .addProperties("path", new StringSchema().example("/feed"))
                .addProperties("timestamp", new StringSchema().format("date-time"));
    }
}

