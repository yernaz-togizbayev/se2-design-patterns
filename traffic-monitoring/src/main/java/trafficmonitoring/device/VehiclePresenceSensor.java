package trafficmonitoring.device;

import trafficmonitoring.observer.ObservableSubject;

/**
 * Vehicle presence sensor device
 */
public class VehiclePresenceSensor extends Device {
    private boolean vehiclePresent = false;

    /**
	 * Constructor for VehiclePresenceSensor
	 *
	 * @param name    Name of the sensor
	 * @param subject Observable subject for notifying state changes
	 */
    VehiclePresenceSensor(String name, ObservableSubject subject) {
        super(name, subject);
    }

    /**
	 * Check if a vehicle is present
	 * @return true if vehicle is present, false otherwise
	 */
    public boolean isVehiclePresent() {
        return vehiclePresent;
    }

    /**
	 * Set vehicle presence status
	 * @param presence true if vehicle is present, false otherwise
	 */
    public void setVehiclePresent(boolean presence) {
        vehiclePresent = presence;
        notifyStateChange("Vehicle presence detected: " + presence + " (Device: " + getName() + ")");
    }
}