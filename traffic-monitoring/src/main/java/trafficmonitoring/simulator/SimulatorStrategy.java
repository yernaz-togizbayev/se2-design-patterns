package trafficmonitoring.simulator;

import trafficmonitoring.device.DeviceFactory;

/**
 * Interface for different simulation strategies
 */
public interface SimulatorStrategy {
	/**
	 * Initialize devices using the provided factory
	 * @param factory DeviceFactory to create devices
	 */
    void initializeDevices(DeviceFactory factory);
    
    /**
     * Execute a simulation step
     * @param step Current simulation step
     */
    void executeStep(int step);
    
    /**
	 * Get the name of the current simulation state
	 * @return Current state name
	 */
    String getStateName();
}