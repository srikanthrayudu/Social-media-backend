package com.pm.contentviewertesting.client;

import com.pm.contentviewertesting.dto.InteractionRequest;
import com.pm.contentviewertesting.dto.ReelDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Component
public class FeedClient {

    private final RestTemplate restTemplate;

    @Autowired(required = false)
    private AuthServiceClient authServiceClient;

    @Value("${viewer.base-url:http://localhost:8083}")
    private String baseUrl;

    @Value("${viewer.use-gateway:true}")
    private boolean useGateway;

    @Value("${viewer.gateway-base-url:http://localhost:8080}")
    private String gatewayBaseUrl;

    @Value("${viewer.feed-path:/api/v1/feed}")
    private String feedPath;

    @Value("${viewer.interaction-path:/api/v1/interaction}")
    private String interactionPath;

    @Value("${viewer.jwt-token:#{null}}")
    private String jwtToken;

    public FeedClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    private String effectiveBase() {
        return useGateway ? gatewayBaseUrl : baseUrl;
    }

    private HttpHeaders createHeaders() {
        HttpHeaders headers = new HttpHeaders();

        // Try to get token from AuthServiceClient if available
        String token = jwtToken;
        if ((token == null || token.isEmpty()) && authServiceClient != null) {
            token = authServiceClient.getToken();
        }

        if (token != null && !token.isEmpty()) {
            String authHeader = token.startsWith("Bearer ") ? token : "Bearer " + token;
            headers.set("Authorization", authHeader);
        }
        return headers;
    }

    public List<ReelDto> getFeed(String userId, int count) {
        String base = effectiveBase();
        String normalizedBase = base.endsWith("/") ? base.substring(0, base.length() - 1) : base;
        String normalizedPath = feedPath.startsWith("/") ? feedPath : "/" + feedPath;
        URI uri = UriComponentsBuilder.fromHttpUrl(normalizedBase + normalizedPath)
                .queryParam("userId", userId)
                .queryParam("count", count)
                .build(true)
                .toUri();

        HttpEntity<?> entity = new HttpEntity<>(createHeaders());
        ResponseEntity<ReelDto[]> resp = restTemplate.exchange(uri, HttpMethod.GET, entity, ReelDto[].class);
        ReelDto[] arr = resp.getBody();
        if (arr == null || arr.length == 0) return Collections.emptyList();
        return Arrays.asList(arr);
    }

    public void postInteraction(InteractionRequest req) {
        String base = effectiveBase();
        String normalizedBase = base.endsWith("/") ? base.substring(0, base.length() - 1) : base;
        String normalizedPath = interactionPath.startsWith("/") ? interactionPath : "/" + interactionPath;

        HttpEntity<InteractionRequest> entity = new HttpEntity<>(req, createHeaders());
        restTemplate.exchange(normalizedBase + normalizedPath, HttpMethod.POST, entity, Void.class);
    }
}
