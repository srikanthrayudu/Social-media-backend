package com.pm.apigateway.docs;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Paths;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.ArraySchema;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.parameters.Parameter;
import io.swagger.v3.oas.models.parameters.RequestBody;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayOpenApiConfig {

    @Bean
    public OpenAPI gatewayOpenAPI() {
        // Security scheme: Bearer JWT
        SecurityScheme bearer = new SecurityScheme()
                .type(SecurityScheme.Type.HTTP)
                .scheme("bearer")
                .bearerFormat("JWT");

        // Error response content referencing GatewayError schema
        Schema<?> errorRef = new Schema<>().$ref("#/components/schemas/GatewayError");
        MediaType jsonError = new MediaType().schema(errorRef);
        Content errorContent = new Content().addMediaType("application/json", jsonError);

        ApiResponse unauthorized = new ApiResponse().description("Unauthorized").content(errorContent);
        ApiResponse forbidden = new ApiResponse().description("Forbidden").content(errorContent);
        ApiResponse tooMany = new ApiResponse().description("Too Many Requests").content(errorContent);

        // Domain schemas (conceptual, as the gateway proxies downstream services)
        Schema<?> feedReel = new Schema<>()
                .type("object")
                .addProperties("id", new Schema<>().type("string").example("u-123-r0"))
                .addProperties("title", new Schema<>().type("string"))
                .addProperties("views", new Schema<>().type("integer").format("int64"))
                .addProperties("likes", new Schema<>().type("integer").format("int64"))
                .addProperties("watchTime", new Schema<>().type("integer").format("int64").description("seconds"))
                .addProperties("shares", new Schema<>().type("integer").format("int64"))
                .addProperties("category", new Schema<>().type("string"))
                .addProperties("score", new Schema<>().type("number").format("double"));

        Schema<?> mediaReel = new Schema<>()
                .type("object")
                .addProperties("id", new Schema<>().type("integer").format("int64"))
                .addProperties("creatorId", new Schema<>().type("string"))
                .addProperties("title", new Schema<>().type("string"))
                .addProperties("description", new Schema<>().type("string"))
                .addProperties("mediaUrl", new Schema<>().type("string").format("uri"))
                .addProperties("thumbnailUrl", new Schema<>().type("string").format("uri"))
                .addProperties("hashtags", new ArraySchema().items(new Schema<>().type("string")))
                .addProperties("tags", new ArraySchema().items(new Schema<>().type("string")))
                .addProperties("categoryBoxes", new ArraySchema().items(new Schema<>().type("string")))
                .addProperties("uploadTimestamp", new Schema<>().type("string").format("date-time"))
                .addProperties("duration", new Schema<>().type("integer").format("int64").description("seconds"))
                .addProperties("status", new Schema<>().type("string").example("READY"));

        Components components = new Components()
                .addSecuritySchemes("bearerAuth", bearer)
                .addSchemas("GatewayError", GatewayError.openapiSchema())
                .addResponses("UnauthorizedError", unauthorized)
                .addResponses("ForbiddenError", forbidden)
                .addResponses("TooManyRequestsError", tooMany)
                .addSchemas("FeedReel", feedReel)
                .addSchemas("MediaReelDto", mediaReel);

        // Paths
        Paths paths = new Paths();

        // GET /feed
        Operation getFeed = new Operation()
                .summary("Get ranked feed (proxied)")
                .description("Returns a ranked list of reels for the user. Requires Bearer JWT.")
                .addParametersItem(new Parameter().name("userId").in("query").required(true).schema(new Schema<>().type("string")))
                .addParametersItem(new Parameter().name("count").in("query").required(false).schema(new Schema<>().type("integer").format("int32")._default(20)))
                .responses(new ApiResponses()
                        .addApiResponse("200", new ApiResponse().description("OK").content(new Content().addMediaType(
                                "application/json",
                                new MediaType().schema(new ArraySchema().items(new Schema<>().$ref("#/components/schemas/FeedReel")))
                        )))
                        .addApiResponse("401", new ApiResponse().$ref("#/components/responses/UnauthorizedError"))
                        .addApiResponse("403", new ApiResponse().$ref("#/components/responses/ForbiddenError"))
                        .addApiResponse("429", new ApiResponse().$ref("#/components/responses/TooManyRequestsError"))
                );
        paths.addPathItem("/feed", new PathItem().get(getFeed));

        // GET /media/reels (list)
        Operation listReels = new Operation()
                .summary("List reels (proxied)")
                .description("Lists reels with optional category filter and pagination. Requires Bearer JWT.")
                .addParametersItem(new Parameter().name("category").in("query").required(false).schema(new Schema<>().type("string")))
                .addParametersItem(new Parameter().name("page").in("query").required(false).schema(new Schema<>().type("integer").format("int32")._default(0)))
                .addParametersItem(new Parameter().name("size").in("query").required(false).schema(new Schema<>().type("integer").format("int32")._default(20)))
                .responses(new ApiResponses()
                        .addApiResponse("200", new ApiResponse().description("OK").content(new Content().addMediaType(
                                "application/json",
                                new MediaType().schema(new ArraySchema().items(new Schema<>().$ref("#/components/schemas/MediaReelDto")))
                        )))
                        .addApiResponse("401", new ApiResponse().$ref("#/components/responses/UnauthorizedError"))
                        .addApiResponse("403", new ApiResponse().$ref("#/components/responses/ForbiddenError"))
                        .addApiResponse("429", new ApiResponse().$ref("#/components/responses/TooManyRequestsError"))
                );

        // POST /media/reels (upload)
        Schema<?> uploadSchema = new Schema<>()
                .type("object")
                .addProperties("file", new Schema<>().type("string").format("binary").description("Video file"))
                .addProperties("creatorId", new Schema<>().type("string"))
                .addProperties("title", new Schema<>().type("string"))
                .addProperties("description", new Schema<>().type("string"))
                .addProperties("hashtags", new Schema<>().type("string").description("comma-separated or repeated fields"))
                .addProperties("tags", new Schema<>().type("string"))
                .addProperties("categoryBoxes", new Schema<>().type("string"));
        RequestBody uploadBody = new RequestBody()
                .required(true)
                .content(new Content().addMediaType("multipart/form-data", new MediaType().schema(uploadSchema)));
        Operation uploadReel = new Operation()
                .summary("Upload reel (proxied)")
                .description("Uploads a video and returns created reel metadata. Requires Bearer JWT.")
                .requestBody(uploadBody)
                .responses(new ApiResponses()
                        .addApiResponse("201", new ApiResponse().description("Created").content(new Content().addMediaType(
                                "application/json",
                                new MediaType().schema(new Schema<>().$ref("#/components/schemas/MediaReelDto"))
                        )))
                        .addApiResponse("400", new ApiResponse().description("Bad Request").content(errorContent))
                        .addApiResponse("401", new ApiResponse().$ref("#/components/responses/UnauthorizedError"))
                        .addApiResponse("403", new ApiResponse().$ref("#/components/responses/ForbiddenError"))
                        .addApiResponse("429", new ApiResponse().$ref("#/components/responses/TooManyRequestsError"))
                );

        // GET /media/reels/{id}
        Operation getReel = new Operation()
                .summary("Get reel by ID (proxied)")
                .description("Returns reel metadata by ID. Requires Bearer JWT.")
                .addParametersItem(new Parameter().name("id").in("path").required(true).schema(new Schema<>().type("integer").format("int64")))
                .responses(new ApiResponses()
                        .addApiResponse("200", new ApiResponse().description("OK").content(new Content().addMediaType(
                                "application/json",
                                new MediaType().schema(new Schema<>().$ref("#/components/schemas/MediaReelDto"))
                        )))
                        .addApiResponse("401", new ApiResponse().$ref("#/components/responses/UnauthorizedError"))
                        .addApiResponse("403", new ApiResponse().$ref("#/components/responses/ForbiddenError"))
                        .addApiResponse("404", new ApiResponse().description("Not Found").content(errorContent))
                        .addApiResponse("429", new ApiResponse().$ref("#/components/responses/TooManyRequestsError"))
                );

        PathItem mediaReels = new PathItem().get(listReels).post(uploadReel);
        PathItem mediaReelById = new PathItem().get(getReel);
        paths.addPathItem("/media/reels", mediaReels);
        paths.addPathItem("/media/reels/{id}", mediaReelById);

        return new OpenAPI()
                .info(new Info()
                        .title("API Gateway")
                        .description("Gateway proxy with JWT security. Protected routes require Bearer token. Common error responses are documented.")
                        .version("1.0.0"))
                .components(components)
                .paths(paths)
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"));
    }
}

