package com.example.collector.controller;

import com.example.collector.service.MetricsPoller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class ApiController {
    private final MetricsPoller poller;

    public ApiController(MetricsPoller poller) {
        this.poller = poller;
    }

    @GetMapping("/api/snapshot")
    public Map<String, ?> snapshot() {
        return poller.snapshotAll();
    }
}
