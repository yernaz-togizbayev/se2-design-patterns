package trafficmonitoring.device;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import trafficmonitoring.observer.ObservableSubject;

/**
 * Factory for creating and configuring devices.
 * <p>
 * This is a variant of the Factory Method pattern: there is one factory method per
 * device type, and every factory method hands the new device to {@link #configure(Device)},
 * which performs the tasks required for each device upon creation:
 * <ul>
 *   <li>connect the device to the observable subject, so observers see its state changes</li>
 *   <li>make sure the device name is unique, since names identify devices in event messages</li>
 *   <li>register the device, so all devices of a simulation can be looked up later</li>
 * </ul>
 * The device constructors are package-private, so code outside this package can only
 * obtain devices through this factory and no device can skip these steps.
 */
public class DeviceFactory {
    private final ObservableSubject subject;
    private final List<Device> createdDevices = new ArrayList<>();

    /**
     * Constructor for DeviceFactory
     * @param subject Observable subject for devices to notify state changes
     */
    public DeviceFactory(ObservableSubject subject) {
        this.subject = subject;
    }

    /**
     * Create and configure a Pedestrian Presence Sensor
     * @param name Name of the sensor
     * @return Configured PedestrianPresenceSensor instance
     */
    public PedestrianPresenceSensor createPedestrianSensor(String name) {
        return configure(new PedestrianPresenceSensor(checkUniqueName(name), subject));
    }

    /**
     * Create and configure a Vehicle Presence Sensor
     * @param name Name of the sensor
     * @return Configured VehiclePresenceSensor instance
     */
    public VehiclePresenceSensor createVehicleSensor(String name) {
        return configure(new VehiclePresenceSensor(checkUniqueName(name), subject));
    }

    /**
     * Create and configure a Traffic Light Sensor/Actuator
     * @param name Name of the traffic light
     * @return Configured TrafficLightSensorActuator instance
     */
    public TrafficLightSensorActuator createTrafficLight(String name) {
        return configure(new TrafficLightSensorActuator(checkUniqueName(name), subject));
    }

    /**
     * Get all devices created by this factory, in creation order
     * @return Copy of the list of created devices
     */
    public List<Device> getCreatedDevices() {
        return new ArrayList<>(createdDevices);
    }

    /**
     * Find a created device by its name
     * @param name Device name
     * @return The device, or an empty Optional if no device with this name was created
     */
    public Optional<Device> findDevice(String name) {
        return createdDevices.stream().filter(device -> device.getName().equals(name)).findFirst();
    }

    /**
     * Common configuration step performed for every newly created device
     * @param device Newly created device
     * @return The same device, now registered
     */
    private <T extends Device> T configure(T device) {
        createdDevices.add(device);
        return device;
    }

    /**
     * Reject names that are already used by a device of this factory
     * @param name Requested device name
     * @return The name, if it is not used yet
     * @throws IllegalArgumentException if a device with this name already exists
     */
    private String checkUniqueName(String name) {
        if (findDevice(name).isPresent()) {
            throw new IllegalArgumentException("Device name \"" + name + "\" was rejected in DeviceFactory: a device with this name already exists");
        }
        return name;
    }
}
