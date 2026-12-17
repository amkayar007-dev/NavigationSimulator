package com.cody.spring.ws.api.controller;


import com.cody.spring.ws.api.dto.DTOs.RouteRequest;
import com.cody.spring.ws.api.service.DriverSimulationService;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.stereotype.Controller;

@Controller
public class DriverSimulationController {

    private final DriverSimulationService simulationService;

    public DriverSimulationController(DriverSimulationService simulationService) {
        this.simulationService = simulationService;
    }

    @MessageMapping("/driver/{driverId}/navigate")
    public void startNavigation(@DestinationVariable String driverId, RouteRequest request) {
        simulationService.startSimulation(
            driverId, request.startLat(), request.startLng(), request.endLat(), request.endLng()
        );
    }
}