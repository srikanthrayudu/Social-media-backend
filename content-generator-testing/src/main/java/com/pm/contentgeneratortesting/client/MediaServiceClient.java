package com.pm.contentgeneratortesting.client;

import com.pm.contentgeneratortesting.config.ContentGenProperties;
import com.pm.contentgeneratortesting.model.ReelDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Modernized MediaServiceClient using ContentGenProperties record.
 * Methods now accept an optional authToken for dynamic authentication.
 */
@Component
public class MediaServiceClient {

    private static final Logger log = LoggerFactory.getLogger(MediaServiceClient.class);

    private final RestClient restClient;
    private final ContentGenProperties props;

    public MediaServiceClient(RestClient restClient, ContentGenProperties props) {
        this.restClient = restClient;
        this.props = props;
    }

    public ReelDto upload(byte[] fileBytes, String filename,
            String creatorId, String title, String description,
            List<String> hashtags, List<String> tags, List<String> categoryBoxes,
            String language, String visibility, String location, String dynamicToken) {
        String url = props.fullUploadUrl();

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();

        // File part
        ByteArrayResource resource = new ByteArrayResource(fileBytes) {
            @Override
            public String getFilename() {
                return filename;
            }
        };
        body.add("file", resource);

        // Text parts
        body.add("creatorId", creatorId);
        body.add("title", title);
        if (description != null)
            body.add("description", description);
        addRepeated(body, "hashtags", hashtags);
        addRepeated(body, "tags", tags);
        addRepeated(body, "categoryBoxes", categoryBoxes);

        // Add language, visibility, and location
        if (language != null && !language.isBlank())
            body.add("language", language);
        if (visibility != null && !visibility.isBlank())
            body.add("visibility", visibility);
        if (location != null && !location.isBlank())
            body.add("location", location);

        RestClient.RequestBodySpec requestSpec = restClient.post()
                .uri(url)
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .accept(MediaType.APPLICATION_JSON)
                .acceptCharset(StandardCharsets.UTF_8);

        applyAuth(requestSpec, dynamicToken);

        ReelDto dto = requestSpec.body(body)
                .retrieve()
                .body(ReelDto.class);

        log.info("Uploaded reel id={} title={} language={} visibility={} location={}",
                dto != null ? dto.id() : null, title, language, visibility, location);
        return dto;
    }

    public ReelDto uploadMetadataOnly(String creatorId, String title, String description,
            List<String> hashtags, List<String> tags, List<String> categoryBoxes,
            String language, String visibility, String location,
            String mediaUrl, String thumbnailUrl, Long durationSeconds, String dynamicToken) {
        // Use metadata-only endpoint
        String baseUrl = props.useGateway() ? props.gatewayBaseUrl() : props.baseUrl();
        baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;

        String url;
        if (props.useGateway()) {
            url = baseUrl + "/api/v1/media/reels/metadata";
        } else {
            url = baseUrl + "/v1/media/reels/metadata";
        }

        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();

        // Text parts only (no file upload)
        body.add("creatorId", creatorId);
        body.add("title", title);
        if (description != null)
            body.add("description", description);
        addRepeatedString(body, "hashtags", hashtags);
        addRepeatedString(body, "tags", tags);
        addRepeatedString(body, "categoryBoxes", categoryBoxes);

        if (language != null && !language.isBlank())
            body.add("language", language);
        if (visibility != null && !visibility.isBlank())
            body.add("visibility", visibility);
        if (location != null && !location.isBlank())
            body.add("location", location);

        // Add existing MinIO URLs
        if (mediaUrl != null && !mediaUrl.isBlank())
            body.add("mediaUrl", mediaUrl);
        if (thumbnailUrl != null && !thumbnailUrl.isBlank())
            body.add("thumbnailUrl", thumbnailUrl);
        if (durationSeconds != null)
            body.add("duration", durationSeconds.toString());

        RestClient.RequestBodySpec requestSpec = restClient.post()
                .uri(url)
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .accept(MediaType.APPLICATION_JSON)
                .acceptCharset(StandardCharsets.UTF_8);

        applyAuth(requestSpec, dynamicToken);

        ReelDto dto = requestSpec.body(body)
                .retrieve()
                .body(ReelDto.class);

        log.info("✨ Uploaded metadata-only reel id={} title={} (reusing video: {})",
                dto != null ? dto.id() : null, title, mediaUrl);
        return dto;
    }

    private void applyAuth(RestClient.RequestBodySpec requestSpec, String dynamicToken) {
        String token = (dynamicToken != null && !dynamicToken.isBlank()) ? dynamicToken : props.jwtToken();

        if (props.useGateway()) {
            if (token != null && !token.isBlank()) {
                requestSpec.header("Authorization", "Bearer " + token);
            } else if (props.apiKey() != null && !props.apiKey().isBlank()) {
                requestSpec.header("X-API-Key", props.apiKey());
            } else {
                log.warn("No authentication configured! Gateway may reject the request.");
            }
        }
    }

    private static void addRepeated(MultiValueMap<String, Object> map, String key, List<String> values) {
        if (values == null)
            return;
        for (String v : values) {
            if (v != null && !v.isBlank()) {
                map.add(key, v);
            }
        }
    }

    private static void addRepeatedString(MultiValueMap<String, String> map, String key, List<String> values) {
        if (values == null)
            return;
        for (String v : values) {
            if (v != null && !v.isBlank()) {
                map.add(key, v);
            }
        }
    }
}
