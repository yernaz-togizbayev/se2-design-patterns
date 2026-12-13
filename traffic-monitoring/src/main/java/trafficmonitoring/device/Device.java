package trafficmonitoring.device;

import trafficmonitoring.observer.ObservableSubject;

/**
 * Base class for all devices in the traffic monitoring system
 */
public abstract class Device {
    private final String name;
    protected final ObservableSubject subject;

    /**
     * Constructor for Device
     *
     * @param name    Name of the device, used to identify it in all event messages
     * @param subject Observable subject for notifying state changes
     * @throws IllegalArgumentException if the name is null or blank
     */
    Device(String name, ObservableSubject subject) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Device name was rejected in " + getClass().getSimpleName() + ": name must not be null or blank");
        }
        this.name = name;
        this.subject = subject;
    }

    /**
     * Get the name of the device
     * @return Device name
     */
    public String getName() {
        return name;
    }

    /**
     * Notify observers about a state change
     * @param message State change message
     */
    protected void notifyStateChange(String message) {
        if (subject != null) {
            subject.notifyDeviceStateChanged(this, message);
        }
    }
}
