package unittest;

import org.junit.jupiter.api.Test;

import trafficmonitoring.device.Device;
import trafficmonitoring.device.LightStatus;
import trafficmonitoring.device.PedestrianPresenceSensor;
import trafficmonitoring.device.TrafficLightSensorActuator;
import trafficmonitoring.device.VehiclePresenceSensor;
import trafficmonitoring.device.DeviceFactory;
import trafficmonitoring.observer.HistoryObserver;
import trafficmonitoring.observer.ObservableSubject;
import trafficmonitoring.simulator.FourWayIntersectionSimulation;
import trafficmonitoring.simulator.Simulator;
import trafficmonitoring.simulator.SingleTrafficLightSimulation;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for DeviceFactory pattern
 */
public class DeviceFactoryTest {
    private DeviceFactory factory;
    private HistoryObserver historyObserver;
    private ObservableSubject subject;

    @BeforeEach
    public void setUp() {
        historyObserver = new HistoryObserver();
        subject = new ObservableSubject();
        subject.attach(historyObserver);
        factory = new DeviceFactory(subject);
    }

    @Test
    public void testCreatePedestrianSensor() {
        PedestrianPresenceSensor sensor = factory.createPedestrianSensor("Test Pedestrian Sensor");
        
        assertNotNull(sensor, "Factory should create pedestrian sensor");
        assertEquals("Test Pedestrian Sensor", sensor.getName(), "Sensor should have correct name");
    }

    @Test
    public void testCreateVehicleSensor() {
        VehiclePresenceSensor sensor = factory.createVehicleSensor("Test Vehicle Sensor");
        
        assertNotNull(sensor, "Factory should create vehicle sensor");
        assertEquals("Test Vehicle Sensor", sensor.getName(), "Sensor should have correct name");
    }

    @Test
    public void testCreateTrafficLight() {
        TrafficLightSensorActuator light = factory.createTrafficLight("Test Traffic Light");
        
        assertNotNull(light, "Factory should create traffic light");
        assertEquals("Test Traffic Light", light.getName(), "Light should have correct name");
    }

    @Test
    public void testCreatedDevicesAreObservable() {
        PedestrianPresenceSensor sensor = factory.createPedestrianSensor("Observable Sensor");
        
        sensor.setPedestrianPresent(true);
        
        assertTrue(historyObserver.containsEvent("Pedestrian presence status: true"), "Created devices should notify observers");
    }

    @Test
    public void testFactoryCreatesMultipleDevices() {
        VehiclePresenceSensor sensor1 = factory.createVehicleSensor("Sensor 1");
        VehiclePresenceSensor sensor2 = factory.createVehicleSensor("Sensor 2");
        TrafficLightSensorActuator light1 = factory.createTrafficLight("Light 1");
        
        assertNotNull(sensor1, "Factory should create first sensor");
        assertNotNull(sensor2, "Factory should create second sensor");
        assertNotNull(light1, "Factory should create light");
        
        assertNotEquals(sensor1.getName(), sensor2.getName(), "Different devices should have different names");
    }

    @Test
    public void testFactoryIntegrationWithSimulation() {
        Simulator simulation = new Simulator(new SingleTrafficLightSimulation());
        simulation.attach(historyObserver);
        
        simulation.simulate(3);

        assertTrue(historyObserver.getEventCount() > 0, "Factory-created devices should work in simulation");
    }

    @Test
    public void testDuplicateNameIsRejected() {
        factory.createTrafficLight("Same Name");

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () -> factory.createVehicleSensor("Same Name"), "Two devices with the same name should not be allowed");
        assertTrue(error.getMessage().contains("Same Name"), "Message should state the rejected name");
        assertEquals(1, factory.getCreatedDevices().size(), "Rejected device should not be registered");
    }

    @Test
    public void testNullOrBlankNameIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> factory.createTrafficLight(null), "Null names should be rejected");
        assertThrows(IllegalArgumentException.class, () -> factory.createPedestrianSensor("   "), "Blank names should be rejected");
        assertTrue(factory.getCreatedDevices().isEmpty(), "Rejected devices should not be registered");
    }

    @Test
    public void testCreatedDevicesAreRegisteredInOrder() {
        PedestrianPresenceSensor pedestrian = factory.createPedestrianSensor("P");
        VehiclePresenceSensor vehicle = factory.createVehicleSensor("V");
        TrafficLightSensorActuator light = factory.createTrafficLight("L");

        assertEquals(List.of(pedestrian, vehicle, light), factory.getCreatedDevices(), "Factory should register every created device in creation order");
    }

    @Test
    public void testGetCreatedDevicesReturnsCopy() {
        factory.createTrafficLight("L");

        factory.getCreatedDevices().clear();

        assertEquals(1, factory.getCreatedDevices().size(), "Changing the returned list should not change the registry");
    }

    @Test
    public void testFindDevice() {
        TrafficLightSensorActuator light = factory.createTrafficLight("L");

        assertSame(light, factory.findDevice("L").orElseThrow(), "Device should be found by name");
        assertTrue(factory.findDevice("Unknown").isEmpty(), "Unknown names should not be found");
    }

    @Test
    public void testNewTrafficLightStartsRed() {
        TrafficLightSensorActuator light = factory.createTrafficLight("L");

        assertEquals(LightStatus.RED, light.getLightStatus(), "New traffic lights should start in the safe state");
    }

    @Test
    public void testEveryDeviceTypeNotifiesThroughSubject() {
        factory.createVehicleSensor("V").setVehiclePresent(true);
        factory.createTrafficLight("L").setLightStatus(LightStatus.GREEN);

        assertEquals(List.of("Vehicle presence detected: true (Device: V)", "Traffic light status changed: GREEN (Device: L)"),
                     historyObserver.getEventHistory(),
                     "All device types should be wired to the subject by the factory");
    }

    @Test
    public void testSimulatorDevicesAreCreatedByItsFactory() {
        Simulator simulation = new Simulator(new SingleTrafficLightSimulation());
        List<String> names = simulation.getDeviceFactory().getCreatedDevices().stream()
                .map(Device::getName).toList();

        assertEquals(List.of("Pedestrian Present", "Left Lane Vehicle Present", "Right Lane Vehicle Present",
                             "Traffic Light Vehicles Left Lane", "Traffic Light Vehicles Right Lane",
                             "Traffic Light Pedestrians 1", "Traffic Light Pedestrians 2"),
                     names, "The strategy should create all its devices through the factory");
    }

    @Test
    public void testSetStrategyUsesFreshFactory() {
        Simulator simulation = new Simulator(new SingleTrafficLightSimulation());
        DeviceFactory first = simulation.getDeviceFactory();
        simulation.attach(historyObserver);

        simulation.setStrategy(new FourWayIntersectionSimulation());
        simulation.simulate(1);

        assertNotSame(first, simulation.getDeviceFactory(), "A new strategy should get a new factory");
        assertEquals(8, simulation.getDeviceFactory().getCreatedDevices().size(), "Only the devices of the new strategy should be registered");
        assertTrue(historyObserver.containsEvent("STEP: 0 (State: North-South Traffic)"), "Simulation should run with the new strategy");
        assertTrue(historyObserver.containsEvent("(Device: East Vehicle Sensor)"), "Devices of the new strategy should reach the observers");
    }

    @Test
    public void testInvalidSimulatorInputIsRejected() {
        Simulator simulation = new Simulator(new SingleTrafficLightSimulation());

        assertThrows(IllegalArgumentException.class, () -> simulation.setStrategy(null), "Null strategy should be rejected");
        assertThrows(IllegalArgumentException.class, () -> simulation.simulate(-1), "Negative step count should be rejected");
    }
}
