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
                          List<String> hashtags, List<String> tags, List<String> categoryBoxes) {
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

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        headers.setAccept(List.of(MediaType.APPLICATION_JSON));
        headers.setAcceptCharset(List.of(StandardCharsets.UTF_8));

        HttpEntity<MultiValueMap<String, Object>> request = new HttpEntity<>(body, headers);
        ResponseEntity<ReelDto> response = restTemplate.postForEntity(url, request, ReelDto.class);
        ReelDto dto = response.getBody();
        log.info("Uploaded reel id={} title={}", dto != null ? dto.id() : null, title);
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
