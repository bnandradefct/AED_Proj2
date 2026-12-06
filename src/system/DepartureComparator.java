package system;

import dataStructures.Comparator;

/**
 * Orders the journeys that depart from a given station: by departure time at
 * that station and, for equal times, by insertion order (older journey first).
 *
 * @author Bernardo Andrade 68024; Rodrigo Pinheiro 69067
 * @version 1.0
 *
 * Space complexity: O(1)
 */
class DepartureComparator implements Comparator<Journey> {

    private static final long serialVersionUID = 1L;
    protected final Station station;

    /**
     * Constructs a comparator for the departures of the given station.
     *
     * @param station the station whose departures are compared
     *
     * Time complexity:
     * - Best case: O(1)
     * - Worst case: O(1)
     */
    DepartureComparator(Station station) {
        this.station = station;
    }

    /**
     * Compares two journeys that depart from the station.
     *
     * @param a the first journey
     * @param b the second journey
     * @return a negative integer, zero, or a positive integer as a departs before, together with, or after b
     *
     * Time complexity:
     * - Best case: O(1)
     * - Worst case: O(n) in case of hash collisions, where n is the number of stops of a journey
     */
    @Override
    public int compare(Journey a, Journey b) {
        int cmp = a.getStop(station).getDepartureTime().compareTo(b.getStop(station).getDepartureTime());
        return cmp != 0 ? cmp : a.compareTo(b);
    }
}