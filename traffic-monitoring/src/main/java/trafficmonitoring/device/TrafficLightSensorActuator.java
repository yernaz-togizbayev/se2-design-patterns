package trafficmonitoring.device;

import trafficmonitoring.observer.ObservableSubject;

/**
 * Traffic Light Sensor/Actuator Device
 */
public class TrafficLightSensorActuator extends Device {
    private LightStatus lightStatus = LightStatus.RED;

    /**
	 * Constructor for TrafficLightSensorActuator
	 *
	 * @param name    Name of the traffic light
	 * @param subject Observable subject for notifying state changes
	 */
    TrafficLightSensorActuator(String name, ObservableSubject subject) {
        super(name, subject);
    }

    /**
	 * Set the status of the traffic light
	 * @param status New light status
	 */
    public void setLightStatus(LightStatus status) {
        lightStatus = status;
        notifyStateChange("Traffic light status changed: " + status + " (Device: " + getName() + ")");
    }

    /**
	 * Get the current status of the traffic light
	 * @return Current light status
	 */
    public LightStatus getLightStatus() {
        return lightStatus;
    }
}