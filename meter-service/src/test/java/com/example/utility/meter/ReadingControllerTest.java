package com.example.utility.meter;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ReadingControllerTest {
    @Autowired
    private MockMvc mvc;

    @Test
    void createsAndRetrievesReading() throws Exception {
        String body = """
                {"meterId":"M-100","readingKwh":12.5,"readAt":"2026-12-25T12:00:00Z","sourceSystem":"DEMO"}
                """;
        String response = mvc.perform(post("/api/readings")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.meterId").value("M-100"))
                .andReturn().getResponse().getContentAsString();

        String id = com.fasterxml.jackson.databind.json.JsonMapper.builder().build()
                .readTree(response).get("id").asText();
        mvc.perform(get("/api/readings/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sourceSystem").value("DEMO"));
    }

    @Test
    void rejectsNegativeReading() throws Exception {
        mvc.perform(post("/api/readings").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"meterId":"M-100","readingKwh":-1,"readAt":"2026-12-25T12:00:00Z","sourceSystem":"DEMO"}
                                """))
                .andExpect(status().isBadRequest());
    }
}

