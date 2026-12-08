package system;

import dataStructures.*;

/**
 * Implementation of a Journey along the railway line.
 *
 * @author Bernardo Andrade 68024; Rodrigo Pinheiro 69067
 * @version 1.1
 *
 * Space complexity: O(n), where n is the number of stops in the journey.
 */
class JourneyClass implements Journey {
    private static final long serialVersionUID = 1L;
    protected final String id;
    protected final int insertionOrder;
    protected final List<Stop> stops;

    /**
     * Constructs a new JourneyClass with the given identifier and insertion order.
     *
     * @param id the journey identifier
     * @param insertionOrder the chronological insertion index
     * @param numStops the expected number of stops
     *
     * Time complexity:
     * - Best case: O(1)
     * - Worst case: O(n), where n is the expected number of stops (allocation of the underlying array)
     */
    public JourneyClass(String id, int insertionOrder, int numStops) {
        this.id = id;
        this.insertionOrder = insertionOrder;
        this.stops = new ArrayClass<Stop>(numStops);
    }

    /**
     * Appends a stop to the end of this journey.
     *
     * @param stop the stop to add
     *
     * Time complexity:
     * - Best case: O(1)
     * - Worst case: O(n) when array resizing occurs, where n is the number of stops in the journey
     */
    public void addStop(Stop stop) {
        stops.addLast(stop);
    }

    /**
     * Returns the unique identifier of the journey.
     *
     * @return the journey identifier
     *
     * Time complexity:
     * - Best case: O(1)
     * - Worst case: O(1)
     */
    @Override
    public String getId() {
        return id;
    }

    /**
     * Returns the chronological insertion order of the journey in the system.
     *
     * @return the 0-based insertion order index
     *
     * Time complexity:
     * - Best case: O(1)
     * - Worst case: O(1)
     */
    @Override
    public int getInsertionOrder() {
        return insertionOrder;
    }

    /**
     * Returns an iterator over the stops of this journey, in travel order.
     *
     * @return iterator of stops
     *
     * Time complexity:
     * - Best case: O(1)
     * - Worst case: O(1)
     */
    @Override
    public Iterator<Stop> stopsIterator() {
        return stops.iterator();
    }

    /**
     * Returns the number of stops made by this journey.
     *
     * @return the number of stops
     *
     * Time complexity:
     * - Best case: O(1)
     * - Worst case: O(1)
     */
    @Override
    public int getNumStops() {
        return stops.size();
    }

    /**
     * Returns the stop at the given 0-based position of the journey.
     *
     * @param index the 0-based stop index
     * @return the stop at that position
     *
     * Time complexity:
     * - Best case: O(1)
     * - Worst case: O(1)
     */
    @Override
    public Stop getStopAt(int index) {
        return stops.get(index);
    }

    /**
     * Checks whether this journey stops at the specified station using binary search
     * over the stops ordered by line position.
     *
     * @param station the station to check
     * @return true if the journey stops at the station, false otherwise
     *
     * Time complexity:
     * - Best case: O(1) when the station is at the middle stop
     * - Worst case: O(log n), where n is the number of stops in the journey
     */
    @Override
    public boolean stopsAt(Station station) {
        return getStop(station) != null;
    }

    /**
     * Returns the stop information for the specified station using binary search
     * over the stops ordered by line position.
     *
     * @param station the station to retrieve the stop for
     * @return the Stop at the station, or null if the journey does not stop there
     *
     * Time complexity:
     * - Best case: O(1) when the station is at the middle stop
     * - Worst case: O(log n), where n is the number of stops in the journey
     */
    @Override
    public Stop getStop(Station station) {
        int target = station.getOrderInLine();
        int low = 0;
        int high = stops.size() - 1;
        while (low <= high) {
            int mid = (low + high) >>> 1;
            Stop s = stops.get(mid);
            int order = s.getStation().getOrderInLine();
            if (order == target) {
                return s;
            } else if (order < target) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        return null;
    }

    /**
     * Counts the number of stops between an origin station and a destination station.
     *
     * @param origin the origin station
     * @param destination the destination station
     * @return the number of stops between origin and destination, or -1 if either stop is missing
     *
     * Time complexity:
     * - Best case: O(1) when both stations are found at the middle stop
     * - Worst case: O(log n), where n is the number of stops in the journey
     */
    @Override
    public int countStopsBetween(Station origin, Station destination) {
        Stop sOrig = getStop(origin);
        Stop sDest = getStop(destination);
        if (sOrig == null || sDest == null) return -1;
        return sDest.getStopIndex() - sOrig.getStopIndex();
    }

    /**
     * Compares this journey with another by insertion order (older first).
     *
     * @param other the other journey
     * @return negative, zero or positive as this journey was added before, is the same as, or was added after other
     *
     * Time complexity:
     * - Best case: O(1)
     * - Worst case: O(1)
     */
    @Override
    public int compareTo(Journey other) {
        return Integer.compare(insertionOrder, other.getInsertionOrder());
    }

    /**
     * Two journeys are equal when their identifiers are equal, ignoring case.
     *
     * @param obj the object to compare with
     * @return true if obj is a journey with the same identifier
     *
     * Time complexity:
     * - Best case: O(1)
     * - Worst case: O(m), where m is the length of the identifier
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Journey)) {
            return false;
        }
        return id.equalsIgnoreCase(((Journey) obj).getId());
    }

    /**
     * Hash code consistent with equals (case-insensitive identifier).
     *
     * @return the hash code
     *
     * Time complexity:
     * - Best case: O(m)
     * - Worst case: O(m), where m is the length of the identifier
     */
    @Override
    public int hashCode() {
        return id.toLowerCase().hashCode();
    }
}
