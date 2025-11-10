package com.pm.contentviewertesting.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "viewer")
public class ViewerProperties {
    private String baseUrl = "http://localhost:8083";
    private boolean useGateway = false;
    private String gatewayBaseUrl = "http://localhost:8080";

    private String feedPath = "/feed";
    private String interactionPath = "/interaction";

    private String jwtToken;

    public String getBaseUrl() { return baseUrl; }
    public void setBaseUrl(String baseUrl) { this.baseUrl = baseUrl; }

    public boolean isUseGateway() { return useGateway; }
    public void setUseGateway(boolean useGateway) { this.useGateway = useGateway; }

    public String getGatewayBaseUrl() { return gatewayBaseUrl; }
    public void setGatewayBaseUrl(String gatewayBaseUrl) { this.gatewayBaseUrl = gatewayBaseUrl; }

    public String getFeedPath() { return feedPath; }
    public void setFeedPath(String feedPath) { this.feedPath = feedPath; }

    public String getInteractionPath() { return interactionPath; }
    public void setInteractionPath(String interactionPath) { this.interactionPath = interactionPath; }

    public String getJwtToken() { return jwtToken; }
    public void setJwtToken(String jwtToken) { this.jwtToken = jwtToken; }

    public String getEffectiveBaseUrl() {
        return useGateway ? gatewayBaseUrl : baseUrl;
    }
}

