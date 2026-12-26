package com.example.utility.meter;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/readings")
public class ReadingController {
    private final Map<UUID, Reading> readings = new ConcurrentHashMap<>();

    @PostMapping
    public ResponseEntity<Reading> create(@Valid @RequestBody ReadingRequest request) {
        UUID id = UUID.randomUUID();
        Reading reading = new Reading(id, request.meterId(), request.readingKwh(),
                request.readAt(), request.sourceSystem());
        readings.put(id, reading);
        return ResponseEntity.created(URI.create("/api/readings/" + id)).body(reading);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Reading> get(@PathVariable UUID id) {
        Reading reading = readings.get(id);
        return reading == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(reading);
    }
}

