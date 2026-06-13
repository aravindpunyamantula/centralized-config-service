package com.example.inventory_service.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class HealthController {

    @GetMapping("/api/inventory/health")
    public Map<String, String> health() {

        return Map.of(
                "status", "UP",
                "configServer", "connected"
        );
    }
}