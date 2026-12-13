package trafficmonitoring.observer;

import java.util.ArrayList;
import java.util.List;

import trafficmonitoring.device.Device;

/**
 * Observable subject that notifies registered observers
 */
public class ObservableSubject {
    private final List<SystemObserver> observers = new ArrayList<>();

    /**
	 * Attach an observer to the subject
	 * @param observer Observer to attach
	 */
    public void attach(SystemObserver observer) {
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    /**
     * Detach an observer from the subject
     * @param observer Observer to detach
     */
    public void detach(SystemObserver observer) {
        observers.remove(observer);
    }
    
	/**
	 * Notify observers about a device state change
	 * @param device Device that changed state
	 * @param message State change message
	 */
    public void notifyDeviceStateChanged(Device device, String message) {
        for (SystemObserver observer : observers) {
            observer.onDeviceStateChanged(device, message);
        }
    }

    /**
	 * Notify observers about a simulation step
	 * @param step Current simulation step
	 * @param stateName Current state name
	 */
    protected void notifySimulationStep(int step, String stateName) {
        for (SystemObserver observer : observers) {
            observer.onSimulationStep(step, stateName);
        }
    }
}