package com.pm.userservice;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class PreferencesPriorityIntegrationTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper om;

    @Test
    void categories_jsonb_endpoints_end_to_end() throws Exception {
        // Create user
        String createJson = "{\n" +
                "  \"name\": \"Carol\",\n" +
                "  \"email\": \"carol@example.com\",\n" +
                "  \"username\": \"carol\"\n" +
                "}";
        long userId = om.readTree(
                mvc.perform(post("/users").contentType(MediaType.APPLICATION_JSON).content(createJson))
                        .andExpect(status().isCreated())
                        .andReturn().getResponse().getContentAsString()
        ).get("id").asLong();

        // GET categories initially -> empty map
        JsonNode get0 = om.readTree(
                mvc.perform(get("/users/" + userId + "/categories"))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$.userId").value(userId))
                        .andReturn().getResponse().getContentAsString()
        );
        assertThat(get0.get("categoryWeights").isObject()).isTrue();
        assertThat(get0.get("categoryWeights").size()).isZero();

        // POST upsert two categories (merge/update)
        String postMerge = "{\n" +
                "  \"categoryWeights\": {\n" +
                "    \"tech\": 0.7,\n" +
                "    \"sports\": 0.2\n" +
                "  },\n" +
                "  \"replace\": false\n" +
                "}";
        JsonNode afterMerge = om.readTree(
                mvc.perform(post("/users/" + userId + "/categories")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(postMerge))
                        .andExpect(status().isOk())
                        .andReturn().getResponse().getContentAsString()
        );
        JsonNode map1 = afterMerge.get("categoryWeights");
        assertThat(map1.get("tech").asDouble()).isEqualTo(0.7);
        assertThat(map1.get("sports").asDouble()).isEqualTo(0.2);

        // POST replace with single category
        String postReplace = "{\n" +
                "  \"categoryWeights\": { \"tech\": 0.9 },\n" +
                "  \"replace\": true\n" +
                "}";
        JsonNode afterReplace = om.readTree(
                mvc.perform(post("/users/" + userId + "/categories")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(postReplace))
                        .andExpect(status().isOk())
                        .andReturn().getResponse().getContentAsString()
        );
        JsonNode map2 = afterReplace.get("categoryWeights");
        assertThat(map2.size()).isEqualTo(1);
        assertThat(map2.get("tech").asDouble()).isEqualTo(0.9);

        // GET categories verify final state
        JsonNode finalGet = om.readTree(
                mvc.perform(get("/users/" + userId + "/categories"))
                        .andExpect(status().isOk())
                        .andReturn().getResponse().getContentAsString()
        );
        assertThat(finalGet.get("categoryWeights").size()).isEqualTo(1);
    }
}

