package unittest;

import org.junit.jupiter.api.Test;

import trafficmonitoring.device.Device;
import trafficmonitoring.observer.ConsoleObserver;
import trafficmonitoring.observer.HistoryObserver;
import trafficmonitoring.observer.SystemObserver;
import trafficmonitoring.simulator.Simulator;
import trafficmonitoring.simulator.SingleTrafficLightSimulation;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for Observer pattern implementation
 */
public class ObserverTest {
    private HistoryObserver historyObserver;
    private Simulator simulation;

    @BeforeEach
    public void setUp() {
        historyObserver = new HistoryObserver();
    }

    @Test
    public void testHistoryObserverRecordsEvents() {
        simulation = new Simulator(new SingleTrafficLightSimulation());
        simulation.attach(historyObserver);

        simulation.simulate(3);

        assertTrue(historyObserver.getEventCount() > 0, "History should contain events after simulation");
    }

    @Test
    public void testHistoryObserverContainsSimulationSteps() {
        simulation = new Simulator(new SingleTrafficLightSimulation());
        simulation.attach(historyObserver);

        simulation.simulate(3);

        assertTrue(historyObserver.containsEvent("STEP: 0"), "History should contain step 0");
        assertTrue(historyObserver.containsEvent("STEP: 1"), "History should contain step 1");
        assertTrue(historyObserver.containsEvent("STEP: 2"), "History should contain step 2");
    }

    @Test
    public void testHistoryObserverContainsDeviceEvents() {
        simulation = new Simulator(new SingleTrafficLightSimulation());
        simulation.attach(historyObserver);

        simulation.simulate(5);

        assertTrue(historyObserver.containsEvent("Pedestrian presence status"), "History should contain pedestrian sensor events");
        assertTrue(historyObserver.containsEvent("Traffic light status changed"), "History should contain traffic light events");
    }

    @Test
    public void testHistoryObserverClearHistory() {
        simulation = new Simulator(new SingleTrafficLightSimulation());
        simulation.attach(historyObserver);

        simulation.simulate(3);
        int countBefore = historyObserver.getEventCount();
        assertTrue(countBefore > 0, "History should have events");

        historyObserver.clearHistory();
        assertEquals(0, historyObserver.getEventCount(), "History should be empty after clear");
    }

    @Test
    public void testMultipleObserversAttached() {
        HistoryObserver history1 = new HistoryObserver();
        HistoryObserver history2 = new HistoryObserver();

        simulation = new Simulator(new SingleTrafficLightSimulation());
        simulation.attach(history1);
        simulation.attach(history2);

        simulation.simulate(3);

        assertEquals(history1.getEventCount(), history2.getEventCount(), "Both observers should receive the same number of events");
    }

    @Test
    public void testObserverDetach() {
        simulation = new Simulator(new SingleTrafficLightSimulation());
        simulation.attach(historyObserver);
        simulation.simulate(2);

        int countAfterFirstRun = historyObserver.getEventCount();

        simulation.detach(historyObserver);
        simulation.simulate(2);

        assertEquals(countAfterFirstRun, historyObserver.getEventCount(), "Detached observer should not receive new events");
    }

    @Test
    public void testDetachObserverThatWasNeverAttached() {
        simulation = new Simulator(new SingleTrafficLightSimulation());

        assertDoesNotThrow(() -> simulation.detach(historyObserver), "Detaching an unknown observer should be ignored");
    }

    @Test
    public void testAttachingSameObserverTwiceDeliversEventsOnce() {
        HistoryObserver reference = new HistoryObserver();

        simulation = new Simulator(new SingleTrafficLightSimulation());
        simulation.attach(historyObserver);
        simulation.attach(historyObserver);
        simulation.attach(reference);

        simulation.simulate(3);

        assertEquals(reference.getEventCount(), historyObserver.getEventCount(), "An observer attached twice should receive each event only once");
    }

    @Test
    public void testGetEventReturnsEventsInOrder() {
        simulation = new Simulator(new SingleTrafficLightSimulation());
        simulation.attach(historyObserver);

        simulation.simulate(1);

        assertEquals("STEP: 0 (State: Vehicle Traffic)", historyObserver.getEvent(0), "First event should be the first simulation step");
        assertEquals("Pedestrian presence status: true (Device: Pedestrian Present)", historyObserver.getEvent(1), "Second event should be the device change made in step 0");
        assertThrows(IndexOutOfBoundsException.class, () -> historyObserver.getEvent(2), "Accessing an event that was not recorded should fail");
    }

    @Test
    public void testStepEventIsNotifiedBeforeDeviceEventsOfThatStep() {
        simulation = new Simulator(new SingleTrafficLightSimulation());
        simulation.attach(historyObserver);

        simulation.simulate(2);

        List<String> history = historyObserver.getEventHistory();
        int step1 = history.indexOf("STEP: 1 (State: Pedestrian Waiting)");
        int lightChangeInStep1 = history.indexOf("Traffic light status changed: ORANGE (Device: Traffic Light Vehicles Left Lane)");

        assertTrue(step1 >= 0 && lightChangeInStep1 > step1, "Step notification should come before the device changes of that step");
    }

    @Test
    public void testGetEventHistoryReturnsCopy() {
        simulation = new Simulator(new SingleTrafficLightSimulation());
        simulation.attach(historyObserver);
        simulation.simulate(2);
        int count = historyObserver.getEventCount();

        List<String> copy = historyObserver.getEventHistory();
        copy.clear();

        assertEquals(count, historyObserver.getEventCount(), "Changing the returned list should not change the recorded history");
    }

    @Test
    public void testContainsEventIsFalseForUnknownEvent() {
        simulation = new Simulator(new SingleTrafficLightSimulation());
        simulation.attach(historyObserver);
        simulation.simulate(3);

        assertFalse(historyObserver.containsEvent("Device that does not exist"), "containsEvent should be false for events that never happened");
    }

    @Test
    public void testHistoryCanBeReusedAfterClear() {
        simulation = new Simulator(new SingleTrafficLightSimulation());
        simulation.attach(historyObserver);
        simulation.simulate(2);
        historyObserver.clearHistory();

        simulation.simulate(1);

        assertEquals("STEP: 0 (State: Pedestrian Traffic)", historyObserver.getEvent(0), "After clearing, the history should record new events from the start");
    }

    @Test
    public void testObserverReceivesTheChangedDevice() {
        simulation = new Simulator(new SingleTrafficLightSimulation());
        Device expected = simulation.getDeviceFactory().findDevice("Pedestrian Present").orElseThrow();
        List<Device> received = new ArrayList<>();

        simulation.attach(new SystemObserver() {
            @Override
            public void onDeviceStateChanged(Device device, String message) {
                received.add(device);
            }

            @Override
            public void onSimulationStep(int step, String stateName) {
            }
        });

        simulation.simulate(1);

        assertEquals(List.of(expected), received, "The observer should receive the device instance that changed its state");
    }

    @Test
    public void testConsoleObserverPrintsEvents() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(output, true));
        try {
            simulation = new Simulator(new SingleTrafficLightSimulation());
            simulation.attach(new ConsoleObserver());
            simulation.simulate(1);
        } finally {
            System.setOut(originalOut);
        }

        String expected = "STEP: 0 (State: Vehicle Traffic)" + System.lineSeparator() + "Pedestrian presence status: true (Device: Pedestrian Present)" + System.lineSeparator();
        assertEquals(expected, output.toString(), "Console observer should print each event on its own line");
    }
}