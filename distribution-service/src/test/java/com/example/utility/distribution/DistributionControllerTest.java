package com.example.utility.distribution;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class DistributionControllerTest {
    private static final String METER_URL = "http://127.0.0.1:8081";

    @Test
    void previewReturnsReadingWithoutSendingItAnywhere() {
        UUID id = UUID.randomUUID();
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        server.expect(requestTo(METER_URL + "/api/readings/" + id))
                .andRespond(withSuccess("""
                        {"id":"%s","meterId":"M-100","readingKwh":42.5,"readAt":"2026-12-25T12:00:00Z","sourceSystem":"DEMO"}
                        """.formatted(id), MediaType.APPLICATION_JSON));

        DistributionPreview preview = new DistributionController(builder, METER_URL)
                .preview(new DistributionRequest(id, "DEMO_DESTINATION")).getBody();

        assertEquals("PREVIEW_READY", preview.status());
        assertEquals(id, preview.reading().id());
        assertEquals("DEMO_DESTINATION", preview.destination());
        server.verify();
    }

    @Test
    void missingReadingIsReportedAsNotFound() {
        UUID id = UUID.randomUUID();
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        server.expect(requestTo(METER_URL + "/api/readings/" + id))
                .andRespond(withStatus(HttpStatus.NOT_FOUND));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> new DistributionController(builder, METER_URL)
                        .preview(new DistributionRequest(id, "DEMO_DESTINATION")));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        server.verify();
    }
}
