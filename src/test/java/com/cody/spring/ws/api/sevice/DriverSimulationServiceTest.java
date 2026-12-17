package com.cody.spring.ws.api.sevice;

import com.cody.spring.ws.api.dto.DTOs.DriverLocationPayload;
import com.cody.spring.ws.api.dto.DTOs.GPSPoint;
import com.cody.spring.ws.api.service.DriverSimulationService;
import com.cody.spring.ws.api.service.RouteService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class DriverSimulationServiceTest {

    private SimpMessagingTemplate messagingTemplate;
    private RouteService routeService;
    private DriverSimulationService simulationService;

    @BeforeEach
    void setUp() {
        messagingTemplate = mock(SimpMessagingTemplate.class);
        routeService = mock(RouteService.class);
        simulationService = new DriverSimulationService(messagingTemplate, routeService);
    }

    @Test
    void startSimulation_singleInterpolatedPoint_sendsFinalPayloadImmediately() {
        GPSPoint point = new GPSPoint(-26.2041, 28.0473);
        when(routeService.getRoadRoute(anyDouble(), anyDouble(), anyDouble(), anyDouble()))
                .thenReturn(List.of(point));
        when(routeService.interpolatePath(List.of(point), 5))
                .thenReturn(List.of(point));

        simulationService.startSimulation("drv-1", -26.2041, 28.0473, -26.2041, 28.0473);

        ArgumentCaptor<DriverLocationPayload> payloadCaptor = ArgumentCaptor.forClass(DriverLocationPayload.class);
        verify(messagingTemplate, times(1))
                .convertAndSend(eq("/topic/driver/drv-1/location"), payloadCaptor.capture());

        DriverLocationPayload sent = payloadCaptor.getValue();
        assertEquals("drv-1", sent.driverId());
        assertEquals(-26.2041, sent.latitude(), 1e-6);
        assertEquals(28.0473, sent.longitude(), 1e-6);
        assertEquals(0.0, sent.bearing(), 1e-6);
        assertEquals(1, sent.stepIndex());
        assertEquals(1, sent.totalSteps());
        assertTrue(sent.isFinished());
    }

    @Test
    void startSimulation_emptyRoute_doesNotPublishAnything() {
        when(routeService.getRoadRoute(anyDouble(), anyDouble(), anyDouble(), anyDouble()))
                .thenReturn(List.of());
        when(routeService.interpolatePath(List.of(), 5))
                .thenReturn(List.of());

        simulationService.startSimulation("drv-2", 0.0, 0.0, 0.0, 0.0);

        verifyNoInteractions(messagingTemplate);
    }

    @Test
    void stopSimulation_whenNotRunning_doesNotThrow() {
        assertDoesNotThrow(() -> simulationService.stopSimulation("non-existent-driver"));
    }
}
