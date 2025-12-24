package com.pm.contentviewertesting.client;

import com.pm.contentviewertesting.config.ViewerProperties;
import com.pm.contentviewertesting.dto.InteractionRequest;
import com.pm.contentviewertesting.dto.ReelDto;
import jakarta.annotation.Nullable;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Feed client using Spring HTTP Interface (FeedServiceHttpClient).
 * Modern replacement for direct RestClient calls.
 */
@Component
public class FeedClient {

    private final FeedServiceHttpClient httpClient;
    private final ViewerProperties props;
    private final AuthServiceClient authServiceClient;

    public FeedClient(FeedServiceHttpClient httpClient, ViewerProperties props, @Nullable AuthServiceClient authServiceClient) {
        this.httpClient = httpClient;
        this.props = props;
        this.authServiceClient = authServiceClient;
    }

    private String getAuthToken() {
        // Try to get token from AuthServiceClient if available
        String token = props.jwtToken();
        if ((token == null || token.isEmpty()) && authServiceClient != null) {
            token = authServiceClient.getToken();
        }

        if (token != null && !token.isEmpty()) {
            return token.startsWith("Bearer ") ? token : "Bearer " + token;
        }
        return null;
    }

    public List<ReelDto> getFeed(String userId, int count) {
        // Note: HTTP Interface proxies don't support dynamic headers easily.
        // For now, use the HTTP interface without auth header.
        // In production, consider using a custom interceptor or different approach.
        ReelDto[] arr = props.useGateway()
                ? httpClient.getFeedViaGateway(userId, count)
                : httpClient.getFeedDirect(userId, count);

        if (arr == null || arr.length == 0)
            return Collections.emptyList();
        return Arrays.asList(arr);
    }

    public void postInteraction(InteractionRequest req) {
        if (props.useGateway()) {
            httpClient.postInteractionViaGateway(req);
        } else {
            httpClient.postInteractionDirect(req);
        }
    }
}
