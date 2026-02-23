package org.ccpc.lab1;


import java.util.List;

public class ResultResponse {
    private String status;
    private String message;
    private double timeMs;
    private List<Segment> segments;

    public ResultResponse(String status, String message, double timeMs, List<Segment> segments) {
        this.status = status;
        this.message = message;
        this.timeMs = timeMs;
        this.segments = segments;
    }

    public String getStatus() { return status; }
    public String getMessage() { return message; }
    public double getTimeMs() { return timeMs; }
    public List<Segment> getSegments() { return segments; }

    public void setStatus(String status) { this.status = status; }
    public void setMessage(String message) { this.message = message; }
    public void setTimeMs(double timeMs) { this.timeMs = timeMs; }
    public void setSegments(List<Segment> segments) { this.segments = segments; }
}