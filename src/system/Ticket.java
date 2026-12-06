package system;

/**
 * Immutable result of a journey search: the selected journey between an origin
 * and a destination station.
 *
 * @param journeyId the identifier of the selected journey, as originally entered
 * @param origin the name of the origin station, as defined in the line
 * @param departureTime the departure time from the origin station
 * @param destination the name of the destination station, as defined in the line
 * @param arrivalTime the arrival time at the destination station
 * @param stops the number of stops between origin and destination
 *
 * @author Bernardo Andrade 68024; Rodrigo Pinheiro 69067
 * @version 1.0
 *
 * Space complexity: O(1)
 */
public record Ticket(String journeyId, String origin, Time departureTime,
                     String destination, Time arrivalTime, int stops) {
}