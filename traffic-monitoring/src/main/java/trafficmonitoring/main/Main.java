package trafficmonitoring.main;

import trafficmonitoring.observer.ConsoleObserver;
import trafficmonitoring.observer.HistoryObserver;
import trafficmonitoring.simulator.FourWayIntersectionSimulation;
import trafficmonitoring.simulator.Simulator;
import trafficmonitoring.simulator.SingleTrafficLightSimulation;

public class Main {
    public static void main(String[] args) {
        // Create observers
        ConsoleObserver consoleObserver = new ConsoleObserver();
        HistoryObserver historyObserver = new HistoryObserver();

        System.out.println("Single Traffic Light Simulation");
        System.out.println("-------------------------------\n");
        // Create simulation with SingleTrafficLight strategy
        Simulator singleLightSimulation = new Simulator(new SingleTrafficLightSimulation());
        singleLightSimulation.attach(consoleObserver);
        singleLightSimulation.attach(historyObserver);
        
        int simulationSteps = 10;
        singleLightSimulation.simulate(simulationSteps);
        
        System.out.println("\nSingle Traffic Light Simulation completed.");
        System.out.println("Total events recorded: " + historyObserver.getEventCount());
        
        // Clear history for next simulation
        historyObserver.clearHistory();
        
        System.out.println("\n\n\nFour-Way Intersection Simulation");
        System.out.println("-------------------------------\n");
        
        // Create simulation with FourWayIntersection strategy
        Simulator fourWaySimulation = new Simulator(new FourWayIntersectionSimulation());
        fourWaySimulation.attach(consoleObserver);
        fourWaySimulation.attach(historyObserver);
        
        fourWaySimulation.simulate(simulationSteps);
        
        System.out.println("\nFour-Way Intersection Simulation completed.");
        System.out.println("Total events recorded: " + historyObserver.getEventCount());
    }
}