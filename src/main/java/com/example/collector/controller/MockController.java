package com.example.collector.controller;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class MockController {

    private Random random = new Random();
    private double success = 1;
    private double errors = 1;

    @GetMapping("/actuator/metrics/custom")
    public Map<String, Object> metrics() {
        // Simula leve oscilação
        success += random.nextInt(100) - 1;
        errors += random.nextInt(10) - 1;
        double latency = 20 + random.nextDouble() * 5;

        Map<String, Object> map = new HashMap<>();
        map.put("success", success);
        map.put("errors", errors);
        map.put("latency_avg", latency);
        return map;
    }
}

