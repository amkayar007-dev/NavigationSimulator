package com.cody.spring.ws.api.service;


import com.cody.spring.ws.api.dto.DTOs.DriverLocationPayload;
import com.cody.spring.ws.api.dto.DTOs.GPSPoint;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledFuture;

@Service
public class DriverSimulationService {

    private final SimpMessagingTemplate messagingTemplate;
    private final RouteService routeService;
    private final ThreadPoolTaskScheduler scheduler;
    private final Map<String, ScheduledFuture<?>> activeSimulations = new ConcurrentHashMap<>();

    public DriverSimulationService(SimpMessagingTemplate messagingTemplate, RouteService routeService) {
        this.messagingTemplate = messagingTemplate;
        this.routeService = routeService;
        this.scheduler = new ThreadPoolTaskScheduler();
        this.scheduler.initialize();
    }

    public void startSimulation(String driverId, double startLat, double startLng, double endLat, double endLng) {
        stopSimulation(driverId);

        List<GPSPoint> rawPath = routeService.getRoadRoute(startLat, startLng, endLat, endLng);
        List<GPSPoint> smoothPath = routeService.interpolatePath(rawPath, 5);

        if (!smoothPath.isEmpty()) {
            stepAlongPath(driverId, smoothPath, 0);
        }
    }

    private void stepAlongPath(String driverId, List<GPSPoint> path, int index) {
        if (index >= path.size()) {
            activeSimulations.remove(driverId);
            return;
        }

        GPSPoint current = path.get(index);
        boolean isLastStep = (index == path.size() - 1);
        
        double bearing = 0.0;
        if (!isLastStep) {
            bearing = routeService.calculateBearing(current, path.get(index + 1));
        }

        DriverLocationPayload payload = new DriverLocationPayload(
            driverId, current.latitude(), current.longitude(), bearing, index + 1, path.size(), isLastStep
        );

        messagingTemplate.convertAndSend("/topic/driver/" + driverId + "/location", payload);

        if (isLastStep) {
            activeSimulations.remove(driverId);
            return;
        }

        ScheduledFuture<?> task = scheduler.schedule(
            () -> stepAlongPath(driverId, path, index + 1),
            Instant.now().plusMillis(300) // 300ms intervals for smooth animation
        );

        activeSimulations.put(driverId, task);
    }

    public void stopSimulation(String driverId) {
        ScheduledFuture<?> existing = activeSimulations.get(driverId);
        if (existing != null) {
            existing.cancel(true);
            activeSimulations.remove(driverId);
        }
    }
}