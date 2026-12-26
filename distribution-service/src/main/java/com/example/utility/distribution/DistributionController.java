package com.example.utility.distribution;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/distributions")
public class DistributionController {
    private final RestClient meterClient;

    public DistributionController(RestClient.Builder builder,
            @Value("${meter.service.base-url}") String meterBaseUrl) {
        this.meterClient = builder.baseUrl(meterBaseUrl).build();
    }

    @PostMapping("/preview")
    public ResponseEntity<DistributionPreview> preview(@Valid @RequestBody DistributionRequest request) {
        try {
            Reading reading = meterClient.get()
                    .uri("/api/readings/{id}", request.readingId())
                    .retrieve()
                    .body(Reading.class);
            if (reading == null) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Meter service returned an empty reading");
            }
            return ResponseEntity.ok(new DistributionPreview(request.readingId(),
                    request.destination(), "PREVIEW_READY", reading));
        } catch (HttpClientErrorException.NotFound exception) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Reading not found");
        }
    }
}
