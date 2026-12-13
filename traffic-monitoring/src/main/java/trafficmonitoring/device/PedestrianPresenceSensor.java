package trafficmonitoring.device;

import trafficmonitoring.observer.ObservableSubject;

/**
 * Pedestrian Presence Sensor Device
 */
public class PedestrianPresenceSensor extends Device {
    private boolean pedestrianPresent = false;

    /**
	 * Constructor for PedestrianPresenceSensor
	 *
	 * @param name    Name of the sensor
	 * @param subject Observable subject for notifying state changes
	 */
    PedestrianPresenceSensor(String name, ObservableSubject subject) {
        super(name, subject);
    }

    /**
	 * Set pedestrian presence status
	 * @param presence true if pedestrian is present, false otherwise
	 */
    public void setPedestrianPresent(boolean presence) {
        pedestrianPresent = presence;
        notifyStateChange("Pedestrian presence status: " + presence + " (Device: " + getName() + ")");
    }

    /**
     * Check if a pedestrian is present
     * @return true if pedestrian is present, false otherwise
     */
    public boolean isPedestrianPresent() {
        return pedestrianPresent;
    }
}