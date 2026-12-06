package system;

import dataStructures.DoublyLinkedList;
import dataStructures.Iterator;
import dataStructures.List;
import dataStructures.SinglyLinkedList;

/**
 * Implementation of a railway line Station.
 *
 * @author Bernardo Andrade 68024; Rodrigo Pinheiro 69067
 * @version 1.0
 *
 * Space complexity: O(n), where n is the number of journeys registered at this station.
 */
class StationClass implements Station {
    private static final long serialVersionUID = 1L;
    protected final String name;
    protected final String lowerName;
    protected final int orderInLine;
    protected final List<Journey> departures;

    /**
     * Constructs a new StationClass with the given name and position in the line.
     *
     * @param name the name of the station
     * @param orderInLine the 0-based order of the station along the line
     *
     * Time complexity:
     * - Best case: O(1)
     * - Worst case: O(1)
     */
    public StationClass(String name, int orderInLine) {
        this.name = name;
        this.lowerName = name.toLowerCase();
        this.orderInLine = orderInLine;
        this.departures = new SinglyLinkedList<>();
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
    public String getName() { return name; }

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
    public int getOrderInLine() { return orderInLine; }

    /**
     * Returns an iterator over the journeys departing from this station.
     *
     * @return iterator of departing journeys, in departure order
     *
     * Time complexity:
     * - Best case: O(1)
     * - Worst case: O(log n), where n is the number of departures
     */
    @Override
    public Iterator<Journey> departuresIterator() {
        return departures.iterator();
    }

    /**
     * Registers a journey as serving this station.
     *
     * @param journey the journey to add
     *
     * Time complexity:
     * - Best case: O(1)
     * - Worst case: O(1)
     */
    @Override
    public void addDeparture(Journey journey) {
        departures.addLast(journey);
    }

    /**
     * Removes a journey from this station's departures list.
     *
     * @param journey the journey to remove
     *
     * Time complexity:
     * - Best case: O(1) when the journey is at the head of the departures list
     * - Worst case: O(n) when the journey is at the tail or absent, where n is the number of departures at this station
     */
    @Override
    public void removeDeparture(Journey journey) {
        Iterator<Journey> it = departures.iterator();
        int idx = 0;
        while (it.hasNext()) {
            if (it.next().getId().equalsIgnoreCase(journey.getId())) {
                departures.remove(idx);
                return;
            }
            idx++;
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
        if (!(obj instanceof StationClass)) {
            return false;
        }
        return lowerName.equals(((StationClass) obj).lowerName);
    }

    /**
     * Hash code consistent with equals (case-insensitive name).
     *
     * @return the hash code
     *
     * Time complexity:
     * - Best case: O(m)
     * - Worst case: O(m), where m is the length of the name
     */
    @Override
    public int hashCode() {
        return lowerName.hashCode();
    }
}
