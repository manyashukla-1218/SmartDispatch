package com.manya.smartdispatch;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class ApiDocsTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;

    @Test
    void everyEndpointHasASummary() throws Exception {
        String docs = mvc.perform(get("/v3/api-docs")).andReturn().getResponse().getContentAsString();
        JsonNode paths = json.readTree(docs).path("paths");

        assertThat(paths.size()).isPositive();
        paths.fields().forEachRemaining(path ->
                path.getValue().fields().forEachRemaining(method ->
                        assertThat(method.getValue().path("summary").asText())
                                .as(method.getKey() + " " + path.getKey())
                                .isNotBlank()));
    }
}
