package system;

import java.io.Serializable;

/**
 * Composite key ordering departing journeys at a station chronologically by
 * departure time and breaking ties by insertion order.
 *
 * @param departureTime the departure time from the station
 * @param insertionOrder the chronological insertion order of the journey
 *
 * @author Bernardo Andrade 68024; Rodrigo Pinheiro 69067
 * @version 1.0
 *
 * Space complexity: O(1)
 */
record DepartureKey(Time departureTime, int insertionOrder)
        implements Comparable<DepartureKey>, Serializable {

    /**
     * Compares this departure key with another chronologically, breaking ties
     * by insertion order (older journey first).
     *
     * @param other the other DepartureKey
     * @return negative, zero, or positive integer
     *
     * Time complexity:
     * - Best case: O(1)
     * - Worst case: O(1)
     */
    @Override
    public int compareTo(DepartureKey other) {
        int cmp = departureTime.compareTo(other.departureTime);
        return cmp != 0 ? cmp : Integer.compare(insertionOrder, other.insertionOrder);
    }
}
