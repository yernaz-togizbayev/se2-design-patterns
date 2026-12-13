package trafficmonitoring.simulator;

import trafficmonitoring.device.DeviceFactory;
import trafficmonitoring.observer.ObservableSubject;

/**
 * Generic simulation class (Context of the Strategy pattern).
 * <p>
 * The concrete simulation configuration is supplied as a {@link SimulatorStrategy}.
 * The simulator is also the subject of the Observer pattern: observers attached to it
 * receive both the simulation steps and the state changes of all devices.
 */
public class Simulator extends ObservableSubject {
    private SimulatorStrategy strategy;
    private DeviceFactory deviceFactory;

    /**
     * Constructor
     * @param strategy Initial simulation strategy
     */
    public Simulator(SimulatorStrategy strategy) {
        setStrategy(strategy);
    }

    /**
     * Set a new simulation strategy. The devices of the new strategy are created
     * by a fresh factory, so the factory only holds the devices of the current strategy.
     * @param strategy New strategy to use
     * @throws IllegalArgumentException if the strategy is null
     */
    public void setStrategy(SimulatorStrategy strategy) {
        if (strategy == null) {
            throw new IllegalArgumentException("Strategy was rejected in Simulator: strategy must not be null");
        }
        this.strategy = strategy;
        this.deviceFactory = new DeviceFactory(this);
        strategy.initializeDevices(deviceFactory);
    }

    /**
     * Run the simulation for a number of steps
     * @param steps Number of steps to simulate
     * @throws IllegalArgumentException if steps is negative
     */
    public void simulate(int steps) {
        if (steps < 0) {
            throw new IllegalArgumentException("Step count " + steps + " was rejected in Simulator: steps must not be negative");
        }
        for (int i = 0; i < steps; i++) {
            notifySimulationStep(i, strategy.getStateName());
            strategy.executeStep(i);
        }
    }

    /**
     * Get the device factory that created the devices of the current strategy
     * @return DeviceFactory instance
     */
    public DeviceFactory getDeviceFactory() {
        return deviceFactory;
    }
}
