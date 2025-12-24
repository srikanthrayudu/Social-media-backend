package com.pm.contentviewertesting.client;

import com.pm.contentviewertesting.dto.InteractionRequest;
import com.pm.contentviewertesting.dto.ReelDto;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;

/**
 * Declarative HTTP client for feed-service using Spring's @HttpExchange.
 * Modern replacement for direct RestClient calls.
 */
@HttpExchange
public interface FeedServiceHttpClient {

    /**
     * Get feed via direct service.
     */
    @GetExchange("/feed")
    ReelDto[] getFeedDirect(
            @RequestParam("userId") String userId,
            @RequestParam("count") int count
    );

    /**
     * Get feed via gateway.
     */
    @GetExchange("/api/v1/feed")
    ReelDto[] getFeedViaGateway(
            @RequestParam("userId") String userId,
            @RequestParam("count") int count
    );

    /**
     * Post interaction via direct service.
     */
    @PostExchange("/interactions")
    void postInteractionDirect(@RequestBody InteractionRequest request);

    /**
     * Post interaction via gateway.
     */
    @PostExchange("/api/v1/feed/interactions")
    void postInteractionViaGateway(@RequestBody InteractionRequest request);
}

