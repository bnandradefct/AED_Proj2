package system;

import java.io.Serializable;

/**
 * Represents a 24-hour time instant in HH:mm format using a fixed cache
 * of all 1440 possible daily time instants.
 *
 * @author Bernardo Andrade 68024; Rodrigo Pinheiro 69067
 * @version 1.1
 *
 * Space complexity: O(1) per instance (with a fixed static cache of 1440 instances).
 */
public class Time implements Serializable, Comparable<Time> {
    private static final long serialVersionUID = 1L;
    private static final Time[] CACHE = new Time[24 * 60];

    static {
        for (int i = 0; i < CACHE.length; i++) {
            CACHE[i] = new Time(i);
        }
    }

    protected final int minutesSinceMidnight;

    /**
     * Constructs a Time instance from minutes elapsed since midnight.
     *
     * @param minutes total minutes since 00:00
     *
     * Time complexity:
     * - Best case: O(1)
     * - Worst case: O(1)
     */
    private Time(int minutes) {
        this.minutesSinceMidnight = minutes;
    }

    /**
     * Validates and parses a string in strict HH:mm 24-hour format into a cached Time object.
     *
     * @param s the string to parse
     * @return a valid Time instance, or null if the format or range is invalid
     *
     * Time complexity:
     * - Best case: O(1)
     * - Worst case: O(1)
     */
    public static Time parse(String s) {
        if (s == null || s.length() != 5 || s.charAt(2) != ':') {
            return null;
        }
        int h1 = s.charAt(0) - '0';
        int h2 = s.charAt(1) - '0';
        int m1 = s.charAt(3) - '0';
        int m2 = s.charAt(4) - '0';
        if (h1 < 0 || h1 > 9 || h2 < 0 || h2 > 9 || m1 < 0 || m1 > 9 || m2 < 0 || m2 > 9) {
            return null;
        }
        int hours = h1 * 10 + h2;
        int minutes = m1 * 10 + m2;
        if (hours > 23 || minutes > 59) {
            return null;
        }
        return CACHE[hours * 60 + minutes];
    }

    /**
     * Returns the cached Time instance corresponding to the given minutes since midnight.
     *
     * @param minutes total minutes since 00:00 (0 to 1439)
     * @return the corresponding Time instance, or null if out of range
     *
     * Time complexity:
     * - Best case: O(1)
     * - Worst case: O(1)
     */
    public static Time fromMinutes(int minutes) {
        if (minutes < 0 || minutes >= CACHE.length) {
            return null;
        }
        return CACHE[minutes];
    }

    /**
     * Returns the total number of minutes elapsed since midnight.
     *
     * @return minutes since midnight
     *
     * Time complexity:
     * - Best case: O(1)
     * - Worst case: O(1)
     */
    public int getMinutes() {
        return minutesSinceMidnight;
    }

    /**
     * Checks if this time is strictly earlier than the given time.
     *
     * @param o the other Time to compare with
     * @return true if this time is before o, false otherwise
     *
     * Time complexity:
     * - Best case: O(1)
     * - Worst case: O(1)
     */
    public boolean isBefore(Time o) {
        return this.minutesSinceMidnight < o.minutesSinceMidnight;
    }

    /**
     * Checks if this time is strictly later than the given time.
     *
     * @param o the other Time to compare with
     * @return true if this time is after o, false otherwise
     *
     * Time complexity:
     * - Best case: O(1)
     * - Worst case: O(1)
     */
    public boolean isAfter(Time o) {
        return this.minutesSinceMidnight > o.minutesSinceMidnight;
    }

    /**
     * Compares this time chronologically with another Time instance.
     *
     * @param o the other Time to compare with
     * @return a negative integer, zero, or a positive integer as this time is earlier than, equal to, or later than o
     *
     * Time complexity:
     * - Best case: O(1)
     * - Worst case: O(1)
     */
    @Override
    public int compareTo(Time o) {
        return Integer.compare(this.minutesSinceMidnight, o.minutesSinceMidnight);
    }

    /**
     * Checks whether this Time equals another object (same minute of the day).
     *
     * @param obj the object to compare with
     * @return true if obj is a Time representing the same instant, false otherwise
     *
     * Time complexity:
     * - Best case: O(1)
     * - Worst case: O(1)
     */
    @Override
    public boolean equals(Object obj) {
        return this == obj || (obj instanceof Time other && this.minutesSinceMidnight == other.minutesSinceMidnight);
    }

    /**
     * Returns a hash code consistent with equals.
     *
     * @return the hash code (minutes since midnight)
     *
     * Time complexity:
     * - Best case: O(1)
     * - Worst case: O(1)
     */
    @Override
    public int hashCode() {
        return minutesSinceMidnight;
    }

    /**
     * Formats this time as a two-digit HH:mm string.
     *
     * @return the formatted time string
     *
     * Time complexity:
     * - Best case: O(1)
     * - Worst case: O(1)
     */
    @Override
    public String toString() {
        int h = minutesSinceMidnight / 60;
        int m = minutesSinceMidnight % 60;
        char[] buf = new char[5];
        buf[0] = (char) ('0' + h / 10);
        buf[1] = (char) ('0' + h % 10);
        buf[2] = ':';
        buf[3] = (char) ('0' + m / 10);
        buf[4] = (char) ('0' + m % 10);
        return new String(buf);
    }
}
