package com.pm.contentgeneratortesting.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "contentgen")
public class ContentGenProperties {
    private String baseUrl;
    private String path;
    private int count = 1;
    private int concurrent = 1;
    private long delayMillis = 0;
    private String sampleFile;
    private boolean enabled = false;

    // New: route through API Gateway when enabled (typically in dev mode)
    private boolean useGateway = false;
    private String gatewayBaseUrl = "http://localhost:8080";

    public String getBaseUrl() { return baseUrl; }
    public void setBaseUrl(String baseUrl) { this.baseUrl = baseUrl; }

    public String getPath() { return path; }
    public void setPath(String path) { this.path = path; }

    public int getCount() { return count; }
    public void setCount(int count) { this.count = count; }

    public int getConcurrent() { return concurrent; }
    public void setConcurrent(int concurrent) { this.concurrent = concurrent; }

    public long getDelayMillis() { return delayMillis; }
    public void setDelayMillis(long delayMillis) { this.delayMillis = delayMillis; }

    public String getSampleFile() { return sampleFile; }
    public void setSampleFile(String sampleFile) { this.sampleFile = sampleFile; }

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }

    public boolean isUseGateway() { return useGateway; }
    public void setUseGateway(boolean useGateway) { this.useGateway = useGateway; }

    public String getGatewayBaseUrl() { return gatewayBaseUrl; }
    public void setGatewayBaseUrl(String gatewayBaseUrl) { this.gatewayBaseUrl = gatewayBaseUrl; }

    public String fullUploadUrl() {
        String selectedBase = useGateway ? gatewayBaseUrl : baseUrl;
        String base = selectedBase.endsWith("/") ? selectedBase.substring(0, selectedBase.length() - 1) : selectedBase;
        String p = path.startsWith("/") ? path : "/" + path;
        return base + p;
    }
}
