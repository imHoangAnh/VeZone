package com.vezone.shared.api.controller;

import java.time.OffsetDateTime;
import java.time.ZoneId;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/health")
public class HealthController {

    private static final ZoneId APP_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    @GetMapping
    public ResponseEntity<HealthResponse> health() {
        return ResponseEntity.ok(new HealthResponse(
                "vezone-backend",
                "ok",
                OffsetDateTime.now(APP_ZONE).toString()
        ));
    }

    public record HealthResponse(String service, String status, String timestamp) {
    }
}
