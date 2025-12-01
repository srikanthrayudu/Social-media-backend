package com.pm.contentgeneratortesting.client;

import com.pm.contentgeneratortesting.config.ContentGenProperties;
import com.pm.contentgeneratortesting.model.ReelDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.nio.charset.StandardCharsets;
import java.util.List;

@Component
public class MediaServiceClient {

    private static final Logger log = LoggerFactory.getLogger(MediaServiceClient.class);

    private final RestTemplate restTemplate;
    private final ContentGenProperties props;

    public MediaServiceClient(RestTemplate restTemplate, ContentGenProperties props) {
        this.restTemplate = restTemplate;
        this.props = props;
    }

    public ReelDto upload(byte[] fileBytes, String filename,
                          String creatorId, String title, String description,
                          List<String> hashtags, List<String> tags, List<String> categoryBoxes,
                          String language, String visibility, String location) {
        String url = props.fullUploadUrl();

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();

        // File part
        ByteArrayResource resource = new ByteArrayResource(fileBytes) {
            @Override
            public String getFilename() {
                return filename;
            }
        };
        HttpHeaders fileHeaders = new HttpHeaders();
        fileHeaders.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        HttpEntity<ByteArrayResource> filePart = new HttpEntity<>(resource, fileHeaders);
        body.add("file", filePart);

        // Text parts
        body.add("creatorId", creatorId);
        body.add("title", title);
        if (description != null) body.add("description", description);
        addRepeated(body, "hashtags", hashtags);
        addRepeated(body, "tags", tags);
        addRepeated(body, "categoryBoxes", categoryBoxes);

        // NEW: Add language, visibility, and location
        if (language != null && !language.isBlank()) body.add("language", language);
        if (visibility != null && !visibility.isBlank()) body.add("visibility", visibility);
        if (location != null && !location.isBlank()) body.add("location", location);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        headers.setAccept(List.of(MediaType.APPLICATION_JSON));
        headers.setAcceptCharset(List.of(StandardCharsets.UTF_8));

        if (props.isUseGateway()) {
            if (props.getJwtToken() != null && !props.getJwtToken().isBlank()) {
                headers.add("Authorization", "Bearer " + props.getJwtToken());
                log.debug("Using JWT token authentication");
            }
            else if (props.getApiKey() != null && !props.getApiKey().isBlank()) {
                headers.add("X-API-Key", props.getApiKey());
                log.debug("Using API Key authentication");
            }
            else {
                log.warn("No authentication configured! Gateway may reject the request.");
            }
        }

        HttpEntity<MultiValueMap<String, Object>> request = new HttpEntity<>(body, headers);
        ResponseEntity<ReelDto> response = restTemplate.postForEntity(url, request, ReelDto.class);
        ReelDto dto = response.getBody();
        log.info("Uploaded reel id={} title={} language={} visibility={} location={}",
                dto != null ? dto.id() : null, title, language, visibility, location);
        return dto;
    }

    /**
     * Upload metadata-only reel using existing video URLs from MinIO
     * This saves storage space by reusing the same video file
     */
    public ReelDto uploadMetadataOnly(String creatorId, String title, String description,
                                      List<String> hashtags, List<String> tags, List<String> categoryBoxes,
                                      String language, String visibility, String location,
                                      String mediaUrl, String thumbnailUrl, Long durationSeconds) {
        // Use metadata-only endpoint
        String baseUrl = props.isUseGateway() ? props.getGatewayBaseUrl() : props.getBaseUrl();
        baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;

        String url;
        if (props.isUseGateway()) {
            url = baseUrl + "/api/v1/media/reels/metadata";
        } else {
            url = baseUrl + "/v1/media/reels/metadata";
        }

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();

        // Text parts only (no file upload)
        body.add("creatorId", creatorId);
        body.add("title", title);
        if (description != null) body.add("description", description);
        addRepeated(body, "hashtags", hashtags);
        addRepeated(body, "tags", tags);
        addRepeated(body, "categoryBoxes", categoryBoxes);

        if (language != null && !language.isBlank()) body.add("language", language);
        if (visibility != null && !visibility.isBlank()) body.add("visibility", visibility);
        if (location != null && !location.isBlank()) body.add("location", location);

        // Add existing MinIO URLs
        if (mediaUrl != null && !mediaUrl.isBlank()) body.add("mediaUrl", mediaUrl);
        if (thumbnailUrl != null && !thumbnailUrl.isBlank()) body.add("thumbnailUrl", thumbnailUrl);
        if (durationSeconds != null) body.add("duration", durationSeconds.toString());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        headers.setAccept(List.of(MediaType.APPLICATION_JSON));
        headers.setAcceptCharset(List.of(StandardCharsets.UTF_8));

        if (props.isUseGateway()) {
            if (props.getJwtToken() != null && !props.getJwtToken().isBlank()) {
                headers.add("Authorization", "Bearer " + props.getJwtToken());
            }
            else if (props.getApiKey() != null && !props.getApiKey().isBlank()) {
                headers.add("X-API-Key", props.getApiKey());
            }
        }

        HttpEntity<MultiValueMap<String, Object>> request = new HttpEntity<>(body, headers);
        ResponseEntity<ReelDto> response = restTemplate.postForEntity(url, request, ReelDto.class);
        ReelDto dto = response.getBody();
        log.info("✨ Uploaded metadata-only reel id={} title={} (reusing video: {})",
                dto != null ? dto.id() : null, title, mediaUrl);
        return dto;
    }

    private static void addRepeated(MultiValueMap<String, Object> map, String key, List<String> values) {
        if (values == null) return;
        for (String v : values) {
            if (v != null && !v.isBlank()) {
                map.add(key, v);
            }
        }
    }
}
