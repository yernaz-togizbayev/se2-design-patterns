package trafficmonitoring.observer;

import trafficmonitoring.device.Device;

/**
 * Observer interface for monitoring system events
 */
public interface SystemObserver {
	/**
	 * Handle device state change events
	 * @param device Device that changed state
	 * @param message State change message
	 */
    void onDeviceStateChanged(Device device, String message);
    
    /**
	 * Handle simulation step events
	 * @param step Current simulation step
	 * @param stateName Current state name
	 */
    void onSimulationStep(int step, String stateName);
}