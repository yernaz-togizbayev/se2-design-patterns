package unittest;

import org.junit.jupiter.api.Test;

import trafficmonitoring.device.Device;
import trafficmonitoring.device.LightStatus;
import trafficmonitoring.device.PedestrianPresenceSensor;
import trafficmonitoring.device.TrafficLightSensorActuator;
import trafficmonitoring.device.VehiclePresenceSensor;
import trafficmonitoring.device.DeviceFactory;
import trafficmonitoring.observer.HistoryObserver;
import trafficmonitoring.observer.SystemObserver;
import trafficmonitoring.simulator.Simulator;
import trafficmonitoring.simulator.SingleTrafficLightSimulation;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for SingleTrafficLightSimulation using HistoryObserver
 */
public class SingleTrafficLightSimulationTest {
    private static final String VEHICLE_LIGHT_LEFT = "Traffic Light Vehicles Left Lane";
    private static final String VEHICLE_LIGHT_RIGHT = "Traffic Light Vehicles Right Lane";
    private static final String PEDESTRIAN_LIGHT_1 = "Traffic Light Pedestrians 1";
    private static final String PEDESTRIAN_LIGHT_2 = "Traffic Light Pedestrians 2";

    private HistoryObserver historyObserver;
    private Simulator simulation;

    @BeforeEach
    public void setUp() {
        historyObserver = new HistoryObserver();
        simulation = new Simulator(new SingleTrafficLightSimulation());
        simulation.attach(historyObserver);
    }

    @Test
    public void testSimulationExecutes() {
        simulation.simulate(10);
        assertTrue(historyObserver.getEventCount() > 0, "Simulation should generate events");
    }

    @Test
    public void testPedestrianSensorActivation() {
        simulation.simulate(5);

        assertTrue(historyObserver.containsEvent("Pedestrian presence status: true"), "Pedestrian sensor should be activated during simulation");
        assertTrue(historyObserver.containsEvent("Pedestrian presence status: false"), "Pedestrian sensor should be deactivated during simulation");
    }

    @Test
    public void testVehicleSensorActivation() {
        simulation.simulate(10);

        assertTrue(historyObserver.containsEvent("Vehicle presence detected"), "Vehicle sensors should detect vehicles during simulation");
    }

    @Test
    public void testTrafficLightStateChanges() {
        simulation.simulate(10);

        assertTrue(historyObserver.containsEvent("Traffic light status changed: RED"), "Traffic lights should change to RED");
        assertTrue(historyObserver.containsEvent("Traffic light status changed: ORANGE"), "Traffic lights should change to ORANGE");
        assertTrue(historyObserver.containsEvent("Traffic light status changed: GREEN"), "Traffic lights should change to GREEN");
    }

    @Test
    public void testSimulationSteps() {
        int steps = 5;
        simulation.simulate(steps);

        for (int i = 0; i < steps; i++) {
            assertTrue(historyObserver.containsEvent("STEP: " + i), "Simulation should record step " + i);
        }
    }

    @Test
    public void testStateTransitions() {
        simulation.simulate(10);

        assertTrue(historyObserver.containsEvent("Vehicle Traffic"), "Should have Vehicle Traffic state");
        assertTrue(historyObserver.containsEvent("Pedestrian Waiting"), "Should have Pedestrian Waiting state");
        assertTrue(historyObserver.containsEvent("Pedestrian Traffic"), "Should have Pedestrian Traffic state");
        assertTrue(historyObserver.containsEvent("Vehicle Waiting"), "Should have Vehicle Waiting state");
    }

    @Test
    public void testInitialStateMatchesLights() {
        DeviceFactory factory = simulation.getDeviceFactory();

        assertEquals(LightStatus.GREEN, light(factory, VEHICLE_LIGHT_LEFT).getLightStatus(), "Vehicles should start with green in state Vehicle Traffic");
        assertEquals(LightStatus.GREEN, light(factory, VEHICLE_LIGHT_RIGHT).getLightStatus(), "Vehicles should start with green in state Vehicle Traffic");
        assertEquals(LightStatus.RED, light(factory, PEDESTRIAN_LIGHT_1).getLightStatus(), "Pedestrians should start with red in state Vehicle Traffic");
        assertEquals(LightStatus.RED, light(factory, PEDESTRIAN_LIGHT_2).getLightStatus(), "Pedestrians should start with red in state Vehicle Traffic");
    }

    @Test
    public void testExactEventSequenceOfOneCycle() {
        simulation.simulate(4);

        List<String> expected = List.of(
                "STEP: 0 (State: Vehicle Traffic)",
                "Pedestrian presence status: true (Device: Pedestrian Present)",
                "STEP: 1 (State: Pedestrian Waiting)",
                "Traffic light status changed: ORANGE (Device: " + VEHICLE_LIGHT_LEFT + ")",
                "Traffic light status changed: ORANGE (Device: " + VEHICLE_LIGHT_RIGHT + ")",
                "Traffic light status changed: RED (Device: " + VEHICLE_LIGHT_LEFT + ")",
                "Traffic light status changed: RED (Device: " + VEHICLE_LIGHT_RIGHT + ")",
                "Traffic light status changed: GREEN (Device: " + PEDESTRIAN_LIGHT_1 + ")",
                "Traffic light status changed: GREEN (Device: " + PEDESTRIAN_LIGHT_2 + ")",
                "Pedestrian presence status: false (Device: Pedestrian Present)",
                "STEP: 2 (State: Pedestrian Traffic)",
                "Vehicle presence detected: true (Device: Left Lane Vehicle Present)",
                "STEP: 3 (State: Vehicle Waiting)",
                "Traffic light status changed: RED (Device: " + PEDESTRIAN_LIGHT_1 + ")",
                "Traffic light status changed: RED (Device: " + PEDESTRIAN_LIGHT_2 + ")",
                "Traffic light status changed: ORANGE (Device: " + VEHICLE_LIGHT_LEFT + ")",
                "Traffic light status changed: ORANGE (Device: " + VEHICLE_LIGHT_RIGHT + ")",
                "Traffic light status changed: GREEN (Device: " + VEHICLE_LIGHT_LEFT + ")",
                "Traffic light status changed: GREEN (Device: " + VEHICLE_LIGHT_RIGHT + ")",
                "Vehicle presence detected: false (Device: Right Lane Vehicle Present)",
                "Vehicle presence detected: false (Device: Left Lane Vehicle Present)");

        assertEquals(expected, historyObserver.getEventHistory(), "One full cycle should produce exactly this sequence of events");
    }

    @Test
    public void testDevicesEndInSafeStateAfterCycle() {
        simulation.simulate(4);
        DeviceFactory factory = simulation.getDeviceFactory();

        assertEquals(LightStatus.GREEN, light(factory, VEHICLE_LIGHT_LEFT).getLightStatus(), "Vehicles should have green again after a full cycle");
        assertEquals(LightStatus.RED, light(factory, PEDESTRIAN_LIGHT_1).getLightStatus(), "Pedestrians should have red again after a full cycle");
        assertFalse(((PedestrianPresenceSensor) factory.findDevice("Pedestrian Present").orElseThrow()).isPedestrianPresent(), "Pedestrian sensor should be reset after crossing");
        assertFalse(((VehiclePresenceSensor) factory.findDevice("Left Lane Vehicle Present").orElseThrow()).isVehiclePresent(), "Vehicle sensor should be reset after vehicles passed");
    }

    @Test
    public void testPedestriansAndVehiclesNeverGreenAtTheSameTime() {
        DeviceFactory factory = simulation.getDeviceFactory();
        TrafficLightSensorActuator[] vehicleLights = {light(factory, VEHICLE_LIGHT_LEFT), light(factory, VEHICLE_LIGHT_RIGHT)};
        TrafficLightSensorActuator[] pedestrianLights = {light(factory, PEDESTRIAN_LIGHT_1), light(factory, PEDESTRIAN_LIGHT_2)};

        // Check the safety condition after every single device state change
        simulation.attach(new SystemObserver() {
            @Override
            public void onDeviceStateChanged(Device device, String message) {
                boolean pedestriansMayWalk = anyGreen(pedestrianLights);
                boolean vehiclesMayDrive = anyNotRed(vehicleLights);
                assertFalse(pedestriansMayWalk && vehiclesMayDrive, "Pedestrians had green while vehicles did not have red, after: " + message);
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

    private static boolean anyGreen(TrafficLightSensorActuator[] lights) {
        for (TrafficLightSensorActuator light : lights) {
            if (light.getLightStatus() == LightStatus.GREEN) return true;
        }
        return false;
    }

    private static boolean anyNotRed(TrafficLightSensorActuator[] lights) {
        for (TrafficLightSensorActuator light : lights) {
            if (light.getLightStatus() != LightStatus.RED) return true;
        }
        return false;
    }
}
