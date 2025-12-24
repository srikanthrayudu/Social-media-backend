package com.pm.apigateway.docs;

import io.swagger.v3.oas.models.media.IntegerSchema;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.media.StringSchema;

/**
 * OpenAPI schema helper for common gateway error responses.
 */
public final class GatewayError {
    private GatewayError() {
    }

    public static Schema<?> openapiSchema() {
        return new Schema<Object>()
                .type("object")
                .addProperty("status", new IntegerSchema().example(401))
                .addProperty("error", new StringSchema().example("Unauthorized"))
                .addProperty("message", new StringSchema().example("Missing or invalid token"))
                .addProperty("path", new StringSchema().example("/feed"))
                .addProperty("timestamp", new StringSchema().format("date-time"));
    }
}
