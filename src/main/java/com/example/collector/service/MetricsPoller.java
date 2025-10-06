package com.example.collector.service;

import com.example.collector.config.InstancesConfig;
import com.example.collector.model.MetricsSnapshot;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import javax.annotation.PostConstruct;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class MetricsPoller {
    private static final Logger logger = LoggerFactory.getLogger(MetricsPoller.class);
    private final InstancesConfig instancesConfig;
    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper mapper = new ObjectMapper();

    // store per-instance time series (max points per instance)
    private final Map<String, Deque<MetricsSnapshot>> data = new ConcurrentHashMap<>();
    private final int maxPoints = 10; // keep last 300 samples (~25 minutes if every 5s)

    public MetricsPoller(InstancesConfig instancesConfig) {
        this.instancesConfig = instancesConfig;
    }

    @PostConstruct
    public void init() {
        if (instancesConfig.getInstances() != null) {
            for (String url : instancesConfig.getInstances()) {
                data.put(url, new ArrayDeque<>());
                data.get(url).addLast(new MetricsSnapshot(System.currentTimeMillis(), 0, 0, 0));
            }
        }
    }

    @Scheduled(fixedDelayString = "${collector.poll-interval-ms:5000}")
    public void pollAll() {
        List<String> instances = instancesConfig.getInstances();
        if (instances == null) return;
        long now = System.currentTimeMillis();
        double totalSuccess = 0;
        double totalError = 0;
        double totalLatency = 0;
        int seen = 0;

        for (String baseUrl : instances) {
            try {
                String url = baseUrl;
                String json = restTemplate.getForObject(url, String.class);
                JsonNode root = mapper.readTree(json);
                // Expecting JSON fields: success, errors, latency_avg (ms)
                double success = getDouble(root, "success");
                double errors = getDouble(root, "errors");
                double latency = getDouble(root, "latency_avg");

                MetricsSnapshot snap = new MetricsSnapshot(now, success, errors, latency);

                Deque<MetricsSnapshot> deque = data.get(baseUrl);
                if (deque == null) {
                    deque = new ArrayDeque<>();
                    data.put(baseUrl, deque);
                }
                deque.addLast(snap);
                if (deque.size() > maxPoints) deque.removeFirst();

                totalSuccess += success;
                totalError += errors;
                totalLatency += latency;
                seen++;
            } catch (Exception e) {
                logger.warn("Falha ao coletar de {}: {}", baseUrl, e.toString());
            }
        }
        // store aggregate under key "AGGREGATE"
        if (seen>0) {
            MetricsSnapshot agg = new MetricsSnapshot(now, totalSuccess, totalError, totalLatency/seen);
            Deque<MetricsSnapshot> aggDeque = data.get("AGGREGATE");
            if (aggDeque == null) {
                aggDeque = new ArrayDeque<>();
                data.put("AGGREGATE", aggDeque);
            }
            aggDeque.addLast(agg);
            if (aggDeque.size() > maxPoints) aggDeque.removeFirst();
        }
    }

    private double getDouble(JsonNode node, String field) {
        if (node.has(field) && node.get(field).isNumber()) return node.get(field).asDouble();
        return 0.0;
    }

    public Map<String, List<MetricsSnapshot>> snapshotAll() {
        Map<String, List<MetricsSnapshot>> out = new HashMap<>();
        for (Map.Entry<String, Deque<MetricsSnapshot>> e : data.entrySet()) {
            out.put(e.getKey(), new ArrayList<>(e.getValue()));
        }
        return out;
    }
}
