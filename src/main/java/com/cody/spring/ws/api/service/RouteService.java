package com.cody.spring.ws.api.service;


import com.cody.spring.ws.api.dto.DTOs.GPSPoint;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;

@Service
public class RouteService {

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper mapper = new ObjectMapper();

    public List<GPSPoint> getRoadRoute(double startLat, double startLng, double endLat, double endLng) {
        String url = String.format(
            "https://router.project-osrm.org/route/v1/driving/%f,%f;%f,%f?overview=full&geometries=geojson",
            startLng, startLat, endLng, endLat
        );

        List<GPSPoint> path = new ArrayList<>();
        try {
            String response = restTemplate.getForObject(url, String.class);
            JsonNode root = mapper.readTree(response);
            JsonNode coordinates = root.path("routes").get(0).path("geometry").path("coordinates");

            for (JsonNode point : coordinates) {
                path.add(new GPSPoint(point.get(1).asDouble(), point.get(0).asDouble()));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return path;
    }

    public List<GPSPoint> interpolatePath(List<GPSPoint> rawPath, int stepsBetween) {
        List<GPSPoint> smoothPath = new ArrayList<>();

        for (int i = 0; i < rawPath.size() - 1; i++) {
            GPSPoint start = rawPath.get(i);
            GPSPoint end = rawPath.get(i + 1);

            for (int step = 0; step < stepsBetween; step++) {
                double t = (double) step / stepsBetween;
                double lat = start.latitude() + t * (end.latitude() - start.latitude());
                double lng = start.longitude() + t * (end.longitude() - start.longitude());
                smoothPath.add(new GPSPoint(lat, lng));
            }
        }
        if (!rawPath.isEmpty()) {
            smoothPath.add(rawPath.get(rawPath.size() - 1));
        }
        return smoothPath;
    }

    public double calculateBearing(GPSPoint start, GPSPoint end) {
        double lat1 = Math.toRadians(start.latitude());
        double lat2 = Math.toRadians(end.latitude());
        double dLng = Math.toRadians(end.longitude() - start.longitude());

        double y = Math.sin(dLng) * Math.cos(lat2);
        double x = Math.cos(lat1) * Math.sin(lat2) - Math.sin(lat1) * Math.cos(lat2) * Math.cos(dLng);

        double bearing = Math.toDegrees(Math.atan2(y, x));
        return (bearing + 360) % 360;
    }
}
