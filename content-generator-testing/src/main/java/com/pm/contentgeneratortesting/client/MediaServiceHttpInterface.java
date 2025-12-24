package com.pm.contentgeneratortesting.client;

import com.pm.contentgeneratortesting.model.ReelDto;
import org.springframework.http.MediaType;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;

/**
 * Declarative HTTP client for media-service using Spring's @HttpExchange.
 * Modern replacement for direct RestClient calls.
 */
@HttpExchange
public interface MediaServiceHttpInterface {

    /**
     * Upload reel with metadata via direct service.
     */
    @PostExchange(value = "/v1/media/reels/upload", contentType = MediaType.MULTIPART_FORM_DATA_VALUE)
    ReelDto uploadDirect(@RequestBody MultiValueMap<String, Object> body);

    /**
     * Upload reel with metadata via gateway.
     */
    @PostExchange(value = "/api/v1/media/reels/upload", contentType = MediaType.MULTIPART_FORM_DATA_VALUE)
    ReelDto uploadViaGateway(@RequestBody MultiValueMap<String, Object> body);

    /**
     * Upload metadata only (no file) via direct service.
     */
    @PostExchange(value = "/v1/media/reels/metadata", contentType = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    ReelDto uploadMetadataDirect(@RequestBody MultiValueMap<String, String> body);

    /**
     * Upload metadata only (no file) via gateway.
     */
    @PostExchange(value = "/api/v1/media/reels/metadata", contentType = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    ReelDto uploadMetadataViaGateway(@RequestBody MultiValueMap<String, String> body);
}

