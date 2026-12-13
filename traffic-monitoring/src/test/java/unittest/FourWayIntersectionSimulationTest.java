package unittest;

import org.junit.jupiter.api.Test;

import trafficmonitoring.device.Device;
import trafficmonitoring.device.LightStatus;
import trafficmonitoring.device.TrafficLightSensorActuator;
import trafficmonitoring.device.DeviceFactory;
import trafficmonitoring.observer.HistoryObserver;
import trafficmonitoring.observer.SystemObserver;
import trafficmonitoring.simulator.FourWayIntersectionSimulation;
import trafficmonitoring.simulator.Simulator;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for FourWayIntersectionSimulation using HistoryObserver
 */
public class FourWayIntersectionSimulationTest {
    private HistoryObserver historyObserver;
    private Simulator simulation;

    @BeforeEach
    public void setUp() {
        historyObserver = new HistoryObserver();
        simulation = new Simulator(new FourWayIntersectionSimulation());
        simulation.attach(historyObserver);
    }

    @Test
    public void testSimulationExecutes() {
        simulation.simulate(10);
        assertTrue(historyObserver.getEventCount() > 0, "Simulation should generate events");
    }

    @Test
    public void testNorthSouthSensors() {
        simulation.simulate(10);

        assertTrue(historyObserver.containsEvent("North Vehicle Sensor") ||
                   historyObserver.containsEvent("South Vehicle Sensor"),
                   "North or South sensors should be activated");
    }

    @Test
    public void testEastWestSensors() {
        simulation.simulate(10);

        assertTrue(historyObserver.containsEvent("East Vehicle Sensor") ||
                   historyObserver.containsEvent("West Vehicle Sensor"),
                   "East or West sensors should be activated");
    }

    @Test
    public void testAllDirectionalLights() {
        simulation.simulate(15);

        assertTrue(historyObserver.containsEvent("North Traffic Light"), "North traffic light should change state");
        assertTrue(historyObserver.containsEvent("South Traffic Light"), "South traffic light should change state");
        assertTrue(historyObserver.containsEvent("East Traffic Light"), "East traffic light should change state");
        assertTrue(historyObserver.containsEvent("West Traffic Light"), "West traffic light should change state");
    }

    @Test
    public void testStateTransitions() {
        simulation.simulate(20);

        assertTrue(historyObserver.containsEvent("North-South Traffic"), "Should have North-South Traffic state");
        assertTrue(historyObserver.containsEvent("East-West Traffic"), "Should have East-West Traffic state");
    }

    @Test
    public void testTrafficLightColors() {
        simulation.simulate(15);

        assertTrue(historyObserver.containsEvent("Traffic light status changed: RED"), "Traffic lights should change to RED");
        assertTrue(historyObserver.containsEvent("Traffic light status changed: ORANGE"), "Traffic lights should change to ORANGE");
        assertTrue(historyObserver.containsEvent("Traffic light status changed: GREEN"), "Traffic lights should change to GREEN");
    }

    @Test
    public void testAlternatingDirections() {
        simulation.simulate(25);

        int nsCount = 0;
        int ewCount = 0;

        for (String event : historyObserver.getEventHistory()) {
            if (event.contains("North-South Traffic")) nsCount++;
            if (event.contains("East-West Traffic")) ewCount++;
        }

        assertTrue(nsCount > 0 && ewCount > 0, "Both North-South and East-West traffic phases should occur");
    }

    @Test
    public void testInitialStateMatchesLights() {
        DeviceFactory factory = simulation.getDeviceFactory();

        assertEquals(LightStatus.GREEN, light(factory, "North Traffic Light").getLightStatus(), "North should start with green in state North-South Traffic");
        assertEquals(LightStatus.GREEN, light(factory, "South Traffic Light").getLightStatus(), "South should start with green in state North-South Traffic");
        assertEquals(LightStatus.RED, light(factory, "East Traffic Light").getLightStatus(), "East should start with red in state North-South Traffic");
        assertEquals(LightStatus.RED, light(factory, "West Traffic Light").getLightStatus(), "West should start with red in state North-South Traffic");
    }

    @Test
    public void testExactStateSequence() {
        simulation.simulate(11);

        List<String> steps = historyObserver.getEventHistory().stream()
                .filter(event -> event.startsWith("STEP: "))
                .toList();

        List<String> expected = List.of(
                "STEP: 0 (State: North-South Traffic)",
                "STEP: 1 (State: North-South Traffic)",
                "STEP: 2 (State: North-South Traffic)",
                "STEP: 3 (State: North-South Waiting)",
                "STEP: 4 (State: East-West Traffic)",
                "STEP: 5 (State: East-West Waiting)",
                "STEP: 6 (State: North-South Traffic)",
                "STEP: 7 (State: North-South Traffic)",
                "STEP: 8 (State: North-South Waiting)",
                "STEP: 9 (State: East-West Traffic)",
                "STEP: 10 (State: East-West Waiting)");

        assertEquals(expected, steps, "States should follow the defined cycle");
    }

    @Test
    public void testSwitchToEastWestSequence() {
        simulation.simulate(4);

        // Step 3 is the North-South Waiting state, which switches the intersection to East-West
        List<String> history = historyObserver.getEventHistory();
        int start = history.indexOf("STEP: 3 (State: North-South Waiting)");
        assertTrue(start >= 0, "Step 3 should be the North-South Waiting state");

        List<String> expected = List.of(
                "Traffic light status changed: ORANGE (Device: North Traffic Light)",
                "Traffic light status changed: ORANGE (Device: South Traffic Light)",
                "Traffic light status changed: RED (Device: North Traffic Light)",
                "Traffic light status changed: RED (Device: South Traffic Light)",
                "Traffic light status changed: ORANGE (Device: East Traffic Light)",
                "Traffic light status changed: ORANGE (Device: West Traffic Light)",
                "Traffic light status changed: GREEN (Device: East Traffic Light)",
                "Traffic light status changed: GREEN (Device: West Traffic Light)",
                "Vehicle presence detected: false (Device: North Vehicle Sensor)",
                "Vehicle presence detected: false (Device: South Vehicle Sensor)");

        assertEquals(expected, history.subList(start + 1, history.size()),
                     "North-South should turn red before East-West turns green");
    }

    @Test
    public void testCrossingDirectionsNeverOpenAtTheSameTime() {
        DeviceFactory factory = simulation.getDeviceFactory();
        TrafficLightSensorActuator[] northSouth = {light(factory, "North Traffic Light"), light(factory, "South Traffic Light")};
        TrafficLightSensorActuator[] eastWest = {light(factory, "East Traffic Light"), light(factory, "West Traffic Light")};

        // Check the safety condition after every single device state change
        simulation.attach(new SystemObserver() {
            @Override
            public void onDeviceStateChanged(Device device, String message) {
                assertFalse(anyNotRed(northSouth) && anyNotRed(eastWest), "North-South and East-West were not red at the same time, after: " + message);
            }

            @Override
            public void onSimulationStep(int step, String stateName) {
            }
        });

        simulation.simulate(50);
    }

    private static TrafficLightSensorActuator light(DeviceFactory factory, String name) {
        return (TrafficLightSensorActuator) factory.findDevice(name).orElseThrow();
    }

    private static boolean anyNotRed(TrafficLightSensorActuator[] lights) {
        for (TrafficLightSensorActuator light : lights) {
            if (light.getLightStatus() != LightStatus.RED) return true;
        }
        return false;
    }
}
