package com.cody.spring.ws.api.sevice;

import com.cody.spring.ws.api.dto.DTOs.GPSPoint;
import com.cody.spring.ws.api.service.RouteService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class RouteServiceTest {

    private RouteService routeService;
    private RestTemplate mockRestTemplate;

    @BeforeEach
    void setUp() {
        routeService = new RouteService();
        mockRestTemplate = mock(RestTemplate.class);
        ReflectionTestUtils.setField(routeService, "restTemplate", mockRestTemplate);
    }

    @Test
    void getRoadRoute_parsesLngLatGeoJsonIntoLatLngPoints() {
        // GeoJSON coordinates are [longitude, latitude]
        String osrmJson = """
                {
                  "routes": [
                    {
                      "geometry": {
                        "coordinates": [
                          [28.0473, -26.2041],
                          [28.0567, -26.1076]
                        ]
                      }
                    }
                  ]
                }
                """;

        when(mockRestTemplate.getForObject(anyString(), eq(String.class))).thenReturn(osrmJson);

        List<GPSPoint> points = routeService.getRoadRoute(-26.2041, 28.0473, -26.1076, 28.0567);

        assertEquals(2, points.size());
        assertEquals(-26.2041, points.get(0).latitude(), 1e-6);
        assertEquals(28.0473, points.get(0).longitude(), 1e-6);
        assertEquals(-26.1076, points.get(1).latitude(), 1e-6);
        assertEquals(28.0567, points.get(1).longitude(), 1e-6);
    }

    @Test
    void getRoadRoute_malformedResponse_returnsEmptyListWithoutThrowing() {
        when(mockRestTemplate.getForObject(anyString(), eq(String.class))).thenReturn("not-json");

        List<GPSPoint> points = routeService.getRoadRoute(-26.2041, 28.0473, -26.1076, 28.0567);

        assertNotNull(points);
        assertTrue(points.isEmpty());
    }

    @Test
    void interpolatePath_twoPointsWithFiveSteps_returnsSixPointsEndingAtDestination() {
        GPSPoint start = new GPSPoint(-26.2041, 28.0473);
        GPSPoint end = new GPSPoint(-26.2141, 28.0573);

        List<GPSPoint> smooth = routeService.interpolatePath(List.of(start, end), 5);

        assertEquals(6, smooth.size());
        assertEquals(start.latitude(), smooth.get(0).latitude(), 1e-9);
        assertEquals(start.longitude(), smooth.get(0).longitude(), 1e-9);
        assertEquals(end.latitude(), smooth.get(5).latitude(), 1e-9);
        assertEquals(end.longitude(), smooth.get(5).longitude(), 1e-9);
    }

    @Test
    void interpolatePath_emptyPath_returnsEmptyList() {
        assertTrue(routeService.interpolatePath(List.of(), 5).isEmpty());
    }

    @Test
    void calculateBearing_cardinalDirections_returnsExpectedDegrees() {
        GPSPoint origin = new GPSPoint(-26.2041, 28.0473);
        GPSPoint dueNorth = new GPSPoint(-25.2041, 28.0473);
        GPSPoint dueEast = new GPSPoint(-26.2041, 29.0473);

        assertEquals(0.0, routeService.calculateBearing(origin, dueNorth), 0.5);
        assertEquals(90.0, routeService.calculateBearing(origin, dueEast), 0.5);
    }
}
