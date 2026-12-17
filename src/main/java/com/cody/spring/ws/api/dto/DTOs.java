package com.cody.spring.ws.api.dto;

public class DTOs {
    public record GPSPoint(double latitude, double longitude) {}

    public record DriverLocationPayload(
        String driverId,
        double latitude,
        double longitude,
        double bearing,
        int stepIndex,
        int totalSteps,
        boolean isFinished
    ) {}

    public record RouteRequest(
        double startLat,
        double startLng,
        double endLat,
        double endLng
    ) {}
}