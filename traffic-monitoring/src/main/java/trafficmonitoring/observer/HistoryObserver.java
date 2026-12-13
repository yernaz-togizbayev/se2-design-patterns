package trafficmonitoring.observer;


import java.util.ArrayList;
import java.util.List;

import trafficmonitoring.device.Device;

/**
 * History observer for recording all system events
 */
public class HistoryObserver implements SystemObserver {
    private final List<String> eventHistory = new ArrayList<>();

    @Override
    public void onDeviceStateChanged(Device device, String message) {
        eventHistory.add(message);
    }

    @Override
    public void onSimulationStep(int step, String stateName) {
        eventHistory.add("STEP: " + step + " (State: " + stateName + ")");
    }

    /**
	 * Get the full event history
	 * @return List of event messages
	 */
    public List<String> getEventHistory() {
        return new ArrayList<>(eventHistory);
    }

    /**
	 * Clear the event history
	 */
    public void clearHistory() {
        eventHistory.clear();
    }

    /**
	 * Get the number of recorded events
	 * @return Number of events
	 */
    public int getEventCount() {
        return eventHistory.size();
    }

    /**
     * Get a specific event by index
     * @param index Event index
     * @return Event message
     */
    public String getEvent(int index) {
        return eventHistory.get(index);
    }

    /**
	 * Check if the history contains an event with the specified substring
	 * @param eventSubstring Substring to search for
	 * @return True if an event contains the substring, false otherwise
	 */
    public boolean containsEvent(String eventSubstring) {
        return eventHistory.stream().anyMatch(event -> event.contains(eventSubstring));
    }
}