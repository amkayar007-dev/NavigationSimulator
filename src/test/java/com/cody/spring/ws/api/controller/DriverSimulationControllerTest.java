package com.cody.spring.ws.api.controller;

import com.cody.spring.ws.api.dto.DTOs.RouteRequest;
import com.cody.spring.ws.api.service.DriverSimulationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.*;

class DriverSimulationControllerTest {

    private DriverSimulationService simulationService;
    private DriverSimulationController controller;

    @BeforeEach
    void setUp() {
        simulationService = mock(DriverSimulationService.class);
        controller = new DriverSimulationController(simulationService);
    }

    @Test
    void startNavigation_delegatesToSimulationServiceWithRouteRequestFields() {
        String driverId = "drv-123";
        RouteRequest request = new RouteRequest(-26.2041, 28.0473, -26.1076, 28.0567);

        controller.startNavigation(driverId, request);

        verify(simulationService, times(1))
                .startSimulation(driverId, -26.2041, 28.0473, -26.1076, 28.0567);
        verifyNoMoreInteractions(simulationService);
    }
}