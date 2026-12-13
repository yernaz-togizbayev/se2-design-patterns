package trafficmonitoring.observer;

import trafficmonitoring.device.Device;

/**
 * Console output observer for real-time monitoring
 */
public class ConsoleObserver implements SystemObserver {
	/**
	 * Log device state change messages to the console
	 */
    @Override
    public void onDeviceStateChanged(Device device, String message) {
        System.out.println(message);
    }

    /**
     * Log simulation step information to the console
     */
    @Override
    public void onSimulationStep(int step, String stateName) {
        System.out.println("STEP: " + step + " (State: " + stateName + ")");
    }
}