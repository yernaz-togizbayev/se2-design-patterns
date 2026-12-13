package trafficmonitoring.simulator;

import trafficmonitoring.device.LightStatus;
import trafficmonitoring.device.TrafficLightSensorActuator;
import trafficmonitoring.device.VehiclePresenceSensor;
import trafficmonitoring.device.DeviceFactory;

/**
 * Four-way intersection simulation strategy (Concrete Strategy).
 * Realized with the existing device types only.
 */
public class FourWayIntersectionSimulation implements SimulatorStrategy {
    private static final int NORTH_SOUTH_TRAFFIC = 0;
    private static final int NORTH_SOUTH_WAITING = 1;
    private static final int EAST_WEST_TRAFFIC = 2;
    private static final int EAST_WEST_WAITING = 3;

    private int state = NORTH_SOUTH_TRAFFIC;
    private final String[] simulationStateNames = {"North-South Traffic", "North-South Waiting", "East-West Traffic", "East-West Waiting"};

    // North-South direction
    private VehiclePresenceSensor northSensor;
    private VehiclePresenceSensor southSensor;
    private TrafficLightSensorActuator northLight;
    private TrafficLightSensorActuator southLight;

    // East-West direction
    private VehiclePresenceSensor eastSensor;
    private VehiclePresenceSensor westSensor;
    private TrafficLightSensorActuator eastLight;
    private TrafficLightSensorActuator westLight;

    @Override
    public void initializeDevices(DeviceFactory factory) {
        // North-South sensors and lights
        northSensor = factory.createVehicleSensor("North Vehicle Sensor");
        southSensor = factory.createVehicleSensor("South Vehicle Sensor");
        northLight = factory.createTrafficLight("North Traffic Light");
        southLight = factory.createTrafficLight("South Traffic Light");

        // East-West sensors and lights
        eastSensor = factory.createVehicleSensor("East Vehicle Sensor");
        westSensor = factory.createVehicleSensor("West Vehicle Sensor");
        eastLight = factory.createTrafficLight("East Traffic Light");
        westLight = factory.createTrafficLight("West Traffic Light");

        // The simulation starts in NORTH_SOUTH_TRAFFIC, so North-South has green and East-West red
        northLight.setLightStatus(LightStatus.GREEN);
        southLight.setLightStatus(LightStatus.GREEN);
    }

    @Override
    public void executeStep(int step) {
        switch (state) {
            case NORTH_SOUTH_TRAFFIC -> {
                // Simulate vehicles arriving from East-West
                if (step % 4 == 0) {
                    eastSensor.setVehiclePresent(true);
                } else if (step % 4 == 1) {
                    westSensor.setVehiclePresent(true);
                }
                
                // After some time, switch to East-West
                if (step % 5 == 2) {
                    state = NORTH_SOUTH_WAITING;
                }
            }
            case NORTH_SOUTH_WAITING -> {
                switchToEastWestTraffic();
                northSensor.setVehiclePresent(false);
                southSensor.setVehiclePresent(false);
                state = EAST_WEST_TRAFFIC;
            }
            case EAST_WEST_TRAFFIC -> {
                // Simulate vehicles arriving from North-South
                if (step % 3 == 0) {
                    northSensor.setVehiclePresent(true);
                } else if (step % 3 == 1) {
                    southSensor.setVehiclePresent(true);
                }
                
                // After some time, switch back to North-South
                if (step % 5 == 4) {
                    state = EAST_WEST_WAITING;
                }
            }
            case EAST_WEST_WAITING -> {
                switchToNorthSouthTraffic();
                eastSensor.setVehiclePresent(false);
                westSensor.setVehiclePresent(false);
                state = NORTH_SOUTH_TRAFFIC;
            }
        }
    }

    @Override
    public String getStateName() {
        return simulationStateNames[state];
    }

    private void switchToNorthSouthTraffic() {
        // Turn East-West red
        eastLight.setLightStatus(LightStatus.ORANGE);
        westLight.setLightStatus(LightStatus.ORANGE);
        eastLight.setLightStatus(LightStatus.RED);
        westLight.setLightStatus(LightStatus.RED);

        // Turn North-South green
        northLight.setLightStatus(LightStatus.ORANGE);
        southLight.setLightStatus(LightStatus.ORANGE);
        northLight.setLightStatus(LightStatus.GREEN);
        southLight.setLightStatus(LightStatus.GREEN);
    }

    private void switchToEastWestTraffic() {
        // Turn North-South red
        northLight.setLightStatus(LightStatus.ORANGE);
        southLight.setLightStatus(LightStatus.ORANGE);
        northLight.setLightStatus(LightStatus.RED);
        southLight.setLightStatus(LightStatus.RED);

        // Turn East-West green
        eastLight.setLightStatus(LightStatus.ORANGE);
        westLight.setLightStatus(LightStatus.ORANGE);
        eastLight.setLightStatus(LightStatus.GREEN);
        westLight.setLightStatus(LightStatus.GREEN);
    }
}