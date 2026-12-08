package system;

import dataStructures.AVLTree;
import dataStructures.Iterator;
import dataStructures.SortedMap;

/**
 * Implementation of a railway line Station.
 *
 * @author Bernardo Andrade 68024; Rodrigo Pinheiro 69067
 * @version 1.1
 *
 * Space complexity: O(n), where n is the number of journeys registered at this station.
 */
class StationClass implements Station {
    private static final long serialVersionUID = 1L;
    protected final String name;
    protected final String lowerName;
    protected final int orderInLine;
    protected final SortedMap<DepartureKey, Journey> departures;

    /**
     * Constructs a new StationClass with the given name and position in the line.
     *
     * @param name the name of the station
     * @param orderInLine the 0-based order of the station along the line
     *
     * Time complexity:
     * - Best case: O(m)
     * - Worst case: O(m), where m is the length of the station name
     */
    public StationClass(String name, int orderInLine) {
        this.name = name;
        this.lowerName = name.toLowerCase();
        this.orderInLine = orderInLine;
        this.departures = new AVLTree<>();
    }

    /**
     * Returns the original name of the station.
     *
     * @return the station name
     *
     * Time complexity:
     * - Best case: O(1)
     * - Worst case: O(1)
     */
    @Override
    public String getName() {
        return name;
    }

    /**
     * Returns the sequential position of the station along the line.
     *
     * @return the 0-based index of the station in the line
     *
     * Time complexity:
     * - Best case: O(1)
     * - Worst case: O(1)
     */
    @Override
    public int getOrderInLine() {
        return orderInLine;
    }

    /**
     * Returns an iterator over the journeys departing from this station,
     * ordered by departure time and then by insertion order.
     *
     * @return iterator of departing journeys, in departure order
     *
     * Time complexity:
     * - Best case: O(1) when the station has no departures or the root has no left child
     * - Worst case: O(log n), where n is the number of departures at this station
     */
    @Override
    public Iterator<Journey> departuresIterator() {
        return departures.values();
    }

    /**
     * Registers a journey as serving this station.
     *
     * @param journey the journey to add
     *
     * Time complexity:
     * - Best case: O(1) when the departures tree is empty
     * - Worst case: O(log n + log k), where n is the number of departures at this station
     *   and k is the number of stops in the journey
     */
    @Override
    public void addDeparture(Journey journey) {
        Time dep = journey.getStop(this).getDepartureTime();
        if (dep != null) {
            departures.put(new DepartureKey(dep, journey.getInsertionOrder()), journey);
        }
    }

    /**
     * Removes a journey from this station's departures collection.
     *
     * @param journey the journey to remove
     *
     * Time complexity:
     * - Best case: O(1) when the departures tree is empty
     * - Worst case: O(log n + log k), where n is the number of departures at this station
     *   and k is the number of stops in the journey
     */
    @Override
    public void removeDeparture(Journey journey) {
        Time dep = journey.getStop(this).getDepartureTime();
        if (dep != null) {
            departures.remove(new DepartureKey(dep, journey.getInsertionOrder()));
        }
    }

    /**
     * Two stations are equal when their names are equal, ignoring case.
     *
     * @param obj the object to compare with
     * @return true if obj is a station with the same name
     *
     * Time complexity:
     * - Best case: O(1)
     * - Worst case: O(m), where m is the length of the name
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof StationClass other)) {
            return false;
        }
        return lowerName.equals(other.lowerName);
    }

    /**
     * Hash code consistent with equals (case-insensitive name).
     *
     * @return the hash code
     *
     * Time complexity:
     * - Best case: O(1) once cached by String
     * - Worst case: O(m), where m is the length of the name
     */
    @Override
    public int hashCode() {
        return lowerName.hashCode();
    }
}
