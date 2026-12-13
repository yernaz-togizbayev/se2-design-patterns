package trafficmonitoring.simulator;

import trafficmonitoring.device.LightStatus;
import trafficmonitoring.device.PedestrianPresenceSensor;
import trafficmonitoring.device.TrafficLightSensorActuator;
import trafficmonitoring.device.VehiclePresenceSensor;
import trafficmonitoring.device.DeviceFactory;

/**
 * Single pedestrian traffic light simulation strategy (Concrete Strategy)
 */
public class SingleTrafficLightSimulation implements SimulatorStrategy {
    private static final int VEHICLE_TRAFFIC = 0;
    private static final int PEDESTRIAN_TRAFFIC = 1;
    private static final int VEHICLE_WAITING = 2;
    private static final int PEDESTRIAN_WAITING = 3;

    private int state = VEHICLE_TRAFFIC;
    private final String[] simulationStateNames = {"Vehicle Traffic", "Pedestrian Traffic", "Vehicle Waiting", "Pedestrian Waiting"};

    private PedestrianPresenceSensor pedestrianSensor;
    private VehiclePresenceSensor vehiclePresenceSensorLeftLane;
    private VehiclePresenceSensor vehiclePresenceSensorRightLane;
    private TrafficLightSensorActuator vehicleTrafficLightLeftLane;
    private TrafficLightSensorActuator vehicleTrafficLightRightLane;
    private TrafficLightSensorActuator pedestrianTrafficLight1;
    private TrafficLightSensorActuator pedestrianTrafficLight2;

    @Override
    public void initializeDevices(DeviceFactory factory) {
        pedestrianSensor = factory.createPedestrianSensor("Pedestrian Present");
        vehiclePresenceSensorLeftLane = factory.createVehicleSensor("Left Lane Vehicle Present");
        vehiclePresenceSensorRightLane = factory.createVehicleSensor("Right Lane Vehicle Present");
        vehicleTrafficLightLeftLane = factory.createTrafficLight("Traffic Light Vehicles Left Lane");
        vehicleTrafficLightRightLane = factory.createTrafficLight("Traffic Light Vehicles Right Lane");
        pedestrianTrafficLight1 = factory.createTrafficLight("Traffic Light Pedestrians 1");
        pedestrianTrafficLight2 = factory.createTrafficLight("Traffic Light Pedestrians 2");

        // The simulation starts in VEHICLE_TRAFFIC, so vehicles have green and pedestrians red
        vehicleTrafficLightLeftLane.setLightStatus(LightStatus.GREEN);
        vehicleTrafficLightRightLane.setLightStatus(LightStatus.GREEN);
    }

    @Override
    public void executeStep(int step) {
        switch (state) {
            case VEHICLE_TRAFFIC -> {
                if (step % 3 == 0) {
                    pedestrianSensor.setPedestrianPresent(true);
                    state = PEDESTRIAN_WAITING;
                }
            }
            case PEDESTRIAN_WAITING -> {
                switchToPedestrianTraffic();
                pedestrianSensor.setPedestrianPresent(false);
                state = PEDESTRIAN_TRAFFIC;
            }
            case PEDESTRIAN_TRAFFIC -> {
                if (step % 3 != 0) {
                    if (step % 2 == 0) {
                        vehiclePresenceSensorLeftLane.setVehiclePresent(true);
                    } else {
                        vehiclePresenceSensorRightLane.setVehiclePresent(true);
                    }
                }
                state = VEHICLE_WAITING;
            }
            case VEHICLE_WAITING -> {
                switchToVehicleTraffic();
                vehiclePresenceSensorRightLane.setVehiclePresent(false);
                vehiclePresenceSensorLeftLane.setVehiclePresent(false);
                state = VEHICLE_TRAFFIC;
            }
        }
    }

    @Override
    public String getStateName() {
        return simulationStateNames[state];
    }

    private void switchToVehicleTraffic() {
        pedestrianTrafficLight1.setLightStatus(LightStatus.RED);
        pedestrianTrafficLight2.setLightStatus(LightStatus.RED);
        
        vehicleTrafficLightLeftLane.setLightStatus(LightStatus.ORANGE);
        vehicleTrafficLightRightLane.setLightStatus(LightStatus.ORANGE);
        
        vehicleTrafficLightLeftLane.setLightStatus(LightStatus.GREEN);
        vehicleTrafficLightRightLane.setLightStatus(LightStatus.GREEN);
    }

    private void switchToPedestrianTraffic() {
        vehicleTrafficLightLeftLane.setLightStatus(LightStatus.ORANGE);
        vehicleTrafficLightRightLane.setLightStatus(LightStatus.ORANGE);
        vehicleTrafficLightLeftLane.setLightStatus(LightStatus.RED);
        vehicleTrafficLightRightLane.setLightStatus(LightStatus.RED);
        pedestrianTrafficLight1.setLightStatus(LightStatus.GREEN);
        pedestrianTrafficLight2.setLightStatus(LightStatus.GREEN);
    }
}