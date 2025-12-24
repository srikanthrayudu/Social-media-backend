package com.pm.contentgeneratortesting;

import com.pm.contentgeneratortesting.client.MediaServiceClient;
import com.pm.contentgeneratortesting.config.ContentGenProperties;
import com.pm.contentgeneratortesting.model.ReelDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.client.ExpectedCount;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.client.match.MockRestRequestMatchers;
import org.springframework.test.web.client.response.MockRestResponseCreators;
import org.springframework.web.client.RestClient;

import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Modernized MediaServiceClientTest using RestClient and MockRestServiceServer.
 */
@SpringBootTest
@TestPropertySource(properties = {
        "contentgen.enabled=false",
        "contentgen.base-url=http://localhost:5555",
        "contentgen.path=/media/reels"
})
class MediaServiceClientTest {

    private final RestClient.Builder restClientBuilder;
    private final ContentGenProperties props;
    private final MediaServiceClient client;

    MockRestServiceServer server;

    MediaServiceClientTest(RestClient.Builder restClientBuilder, ContentGenProperties props, MediaServiceClient client) {
        this.restClientBuilder = restClientBuilder;
        this.props = props;
        this.client = client;
    }

    @BeforeEach
    void setUp() {
        // Bind to the RestClient builder to capture requests
        server = MockRestServiceServer.bindTo(restClientBuilder).build();
    }

    @Test
    void upload_shouldPostMultipartAndReturnDto() {
        String url = props.fullUploadUrl();
        String json = """
                {
                    "id":1,
                    "creatorId":"user-1234",
                    "title":"Sample",
                    "description":"d",
                    "mediaUrl":"http://example/media.mp4",
                    "thumbnailUrl":"http://example/thumb.jpg",
                    "hashtags":["#a","#b"],
                    "tags":["@x"],
                    "categoryBoxes":["c1"],
                    "uploadTimestamp":"2024-01-01T00:00:00Z",
                    "duration":12,
                    "status":"READY"
                }
                """;

        server.expect(ExpectedCount.once(), MockRestRequestMatchers.requestTo(url))
                .andExpect(MockRestRequestMatchers.method(HttpMethod.POST))
                .andExpect(request -> {
                    MediaType ct = request.getHeaders().getContentType();
                    assertThat(ct).isNotNull();
                    assertThat(ct.getType()).isEqualTo("multipart");
                })
                .andRespond(MockRestResponseCreators.withSuccess(json,
                        new MediaType(MediaType.APPLICATION_JSON, StandardCharsets.UTF_8)));

        byte[] bytes = new byte[] { 1, 2, 3, 4 };
        ReelDto dto = client.upload(bytes, "test.mp4", "user-1234", "Sample", "d",
                List.of("#a", "#b"), List.of("@x"), List.of("c1"),
                "en", "PUBLIC", "Test Location", null);

        assertThat(dto).isNotNull();
        assertThat(dto.id()).isEqualTo(1L);
        assertThat(dto.creatorId()).isEqualTo("user-1234");
        assertThat(dto.title()).isEqualTo("Sample");
        assertThat(dto.mediaUrl()).isEqualTo("http://example/media.mp4");
        assertThat(dto.thumbnailUrl()).isEqualTo("http://example/thumb.jpg");

        server.verify();
    }
}
