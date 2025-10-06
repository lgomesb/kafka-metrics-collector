package com.example.collector.model;

public class MetricsSnapshot {
    private long timestamp;
    private double successCount;
    private double errorCount;
    private double latencyMeanMs;

    public MetricsSnapshot() {}

    public MetricsSnapshot(long timestamp, double successCount, double errorCount, double latencyMeanMs) {
        this.timestamp = timestamp;
        this.successCount = successCount;
        this.errorCount = errorCount;
        this.latencyMeanMs = latencyMeanMs;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public double getSuccessCount() {
        return successCount;
    }

    public void setSuccessCount(double successCount) {
        this.successCount = successCount;
    }

    public double getErrorCount() {
        return errorCount;
    }

    public void setErrorCount(double errorCount) {
        this.errorCount = errorCount;
    }

    public double getLatencyMeanMs() {
        return latencyMeanMs;
    }

    public void setLatencyMeanMs(double latencyMeanMs) {
        this.latencyMeanMs = latencyMeanMs;
    }
}
