package system;

import dataStructures.*;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serial;
import java.io.Serializable;

/**
 * Implementation of the transportation network directory managing stations and
 * journeys.
 *
 * @author Bernardo Andrade 68024; Rodrigo Pinheiro 69067
 * @version 1.1
 *
 * Space complexity: O(s + j * k), where s is the number of stations on the
 * line, j is the number of registered journeys, and k is the average number of
 * stops per journey.
 */
public class StationsDirectoryClass implements StationsDirectory, Serializable {

    private static final long serialVersionUID = 2L;

    private static final int INITIAL_STATIONS_CAPACITY = 100;
    private static final int INITIAL_JOURNEYS_CAPACITY = 100;

    private transient List<Station> lineStations;
    private transient Map<String, Station> stationsMap;
    private transient Map<String, Journey> journeysMap;
    private transient int insertionCounter;

    /**
     * Constructs an empty StationsDirectoryClass.
     *
     * Time complexity:
     * - Best case: O(1)
     * - Worst case: O(1)
     */
    public StationsDirectoryClass() {
        this.lineStations = new SinglyLinkedList<>();
        this.stationsMap = new SepChainHashTable<>(INITIAL_STATIONS_CAPACITY);
        this.journeysMap = new SepChainHashTable<>(INITIAL_JOURNEYS_CAPACITY);
        this.insertionCounter = 0;
    }

    /**
     * Returns the total number of stations loaded in the line.
     *
     * @return the station count
     *
     * Time complexity:
     * - Best case: O(1)
     * - Worst case: O(1)
     */
    @Override
    public int getStationCount() {
        return lineStations.size();
    }

    /**
     * Initializes and adds a new station to the end of the line.
     *
     * @param stationName the name of the station
     *
     * Time complexity:
     * - Best case: O(1)
     * - Worst case: O(n) when rehashing occurs, where n is the number of stations
     */
    @Override
    public void initStation(String stationName) {
        Station st = new StationClass(stationName, lineStations.size());
        lineStations.addLast(st);
        stationsMap.put(stationName.toLowerCase(), st);
    }

    /**
     * Checks whether a station with the given name exists in the line.
     *
     * @param name the name of the station
     * @return true if the station exists, false otherwise
     *
     * Time complexity:
     * - Best case: O(1)
     * - Worst case: O(n) in case of hash collisions, where n is the number of stations
     */
    @Override
    public boolean hasStation(String name) {
        return getStation(name) != null;
    }

    /**
     * Checks if the origin station precedes the destination station along the
     * line.
     *
     * @param originName the name of the origin station
     * @param destName the name of the destination station
     * @return true if both stations exist and origin comes before destination,
     * false otherwise
     *
     * Time complexity:
     * - Best case: O(1)
     * - Worst case: O(n) in case of hash collisions, where n is the number of stations
     */
    @Override
    public boolean isValidOrder(String originName, String destName) {
        Station origin = getStation(originName);
        Station dest = getStation(destName);
        if (origin == null || dest == null) {
            return false;
        }
        return origin.getOrderInLine() < dest.getOrderInLine();
    }

    /**
     * Checks whether a journey with the given identifier already exists.
     *
     * @param journeyId the journey identifier
     * @return true if the journey exists, false otherwise
     *
     * Time complexity:
     * - Best case: O(1)
     * - Worst case: O(n) in case of hash collisions, where n is the number of registered journeys
     */
    @Override
    public boolean hasJourney(String journeyId) {
        if (journeyId == null) {
            return false;
        }
        return journeysMap.get(journeyId.toLowerCase()) != null;
    }

    /**
     * Adds a new journey with its sequence of stops to the transportation
     * network.
     *
     * @param id the unique journey identifier
     * @param stopsData flattened list of stop entries (station name, arrival
     * time, departure time)
     * @return true if the journey was added, false if a journey with the same
     * ID already exists
     *
     * Time complexity:
     * - Best case: O(1) when the journey identifier already exists
     * - Worst case: O(n * (log d + log n) + m) when rehashing occurs, where n is the
     * number of stops in the journey, d is the max departures per station, and m
     * is the total number of registered journeys
     */
    @Override
    public boolean addJourney(String id, List<String> stopsData) {
        if (hasJourney(id)) {
            return false;
        }
        JourneyClass journey = new JourneyClass(id, insertionCounter++, stopsData.size() / 3);
        Iterator<String> it = stopsData.iterator();
        int index = 0;
        while (it.hasNext()) {
            String stationName = it.next();
            String arr = it.next();
            String dep = it.next();
            Station st = getStation(stationName);
            Stop stop = new StopClass(st, Time.parse(arr), Time.parse(dep), index++);
            journey.addStop(stop);
            st.addDeparture(journey);
        }

        journeysMap.put(id.toLowerCase(), journey);
        return true;
    }

    /**
     * Removes an existing journey from the transportation network.
     *
     * @param journeyId the identifier of the journey to remove
     * @return true if the journey was found and removed, false otherwise
     *
     * Time complexity:
     * - Best case: O(1) when the journey does not exist
     * - Worst case: O(n * (log d + log n) + k), where n is the number of stops in the journey,
     * d is the max departures per station, and k is the total number of registered journeys
     */
    @Override
    public boolean removeJourney(String journeyId) {
        Journey journey = journeysMap.get(journeyId.toLowerCase());
        if (journey == null) {
            return false;
        }

        journeysMap.remove(journeyId.toLowerCase());

        Iterator<Stop> it = journey.stopsIterator();
        while (it.hasNext()) {
            Stop stop = it.next();
            stop.getStation().removeDeparture(journey);
        }
        return true;
    }

    /**
     * Finds the earliest direct journey from origin to destination at or after
     * the passenger's arrival time.
     *
     * @param originName the origin station name
     * @param destName the destination station name
     * @param passengerTime the passenger's arrival time at the origin station
     * @return a Ticket for the best matching journey, or null if none is available
     *
     * Time complexity:
     * - Best case: O(1) when either station does not exist
     * - Worst case: O(d * log k), where d is the number of journeys departing from the origin station
     *   and k is the average number of stops per journey
     */
    @Override
    public Ticket findJourney(String originName, String destName, Time passengerTime) {
        Station origin = getStation(originName);
        Station dest = getStation(destName);
        if (origin == null || dest == null) {
            return null;
        }

        Iterator<Journey> it = origin.departuresIterator();
        while (it.hasNext()) {
            Journey j = it.next();
            Stop origStop = j.getStop(origin);
            Time dep = origStop.getDepartureTime();

            if (!dep.isBefore(passengerTime)) {
                Stop destStop = j.getStop(dest);
                if (destStop != null && origStop.getStopIndex() < destStop.getStopIndex()) {
                    return new Ticket(
                            j.getId(),
                            origin.getName(),
                            dep,
                            dest.getName(),
                            destStop.getArrivalTime(),
                            destStop.getStopIndex() - origStop.getStopIndex()
                    );
                }
            }
        }
        return null;
    }

    /**
     * Finds the direct journey with the minimum number of stops within a given
     * departure time interval.
     *
     * @param originName the origin station name
     * @param destName the destination station name
     * @param minTime the minimum departure time
     * @param maxTime the maximum departure time
     * @return a Ticket for the best matching journey, or null if none is available
     *
     * Time complexity:
     * - Best case: O(1) when either station does not exist
     * - Worst case: O(d * log k), where d is the number of journeys departing from the origin station
     *   and k is the average number of stops per journey
     */
    @Override
    public Ticket findJourneyMinStops(String originName, String destName, Time minTime, Time maxTime) {
        Station origin = getStation(originName);
        Station dest = getStation(destName);
        if (origin == null || dest == null) {
            return null;
        }

        Journey bestJourney = null;
        int minStops = Integer.MAX_VALUE;
        Time bestArrTime = null;
        Time bestDepTime = null;

        Iterator<Journey> it = origin.departuresIterator();
        while (it.hasNext()) {
            Journey j = it.next();
            Stop origStop = j.getStop(origin);
            Time dep = origStop.getDepartureTime();

            if (dep.isBefore(minTime)) {
                continue;
            }
            if (dep.isAfter(maxTime)) {
                break;
            }

            Stop destStop = j.getStop(dest);
            if (destStop != null && origStop.getStopIndex() < destStop.getStopIndex()) {
                Time arr = destStop.getArrivalTime();
                int stops = destStop.getStopIndex() - origStop.getStopIndex();

                if (bestJourney == null
                        || stops < minStops
                        || (stops == minStops && (arr.isBefore(bestArrTime)
                        || (arr.compareTo(bestArrTime) == 0 && (dep.isBefore(bestDepTime)
                        || (dep.compareTo(bestDepTime) == 0 && j.getInsertionOrder() < bestJourney.getInsertionOrder())))))) {
                    bestJourney = j;
                    minStops = stops;
                    bestArrTime = arr;
                    bestDepTime = dep;
                }
            }
        }

        if (bestJourney == null) {
            return null;
        }
        return new Ticket(
                bestJourney.getId(),
                origin.getName(),
                bestDepTime,
                dest.getName(),
                bestArrTime,
                minStops
        );
    }

    /**
     * Determines the minimum number of transfers required to travel from the
     * origin station to the destination station using breadth-first search
     * over stations, where each journey connects a boarding stop to every
     * later stop.
     *
     * @param origin the origin station name
     * @param destination the destination station name
     * @return the minimum number of transfers, or -1 if the destination is unreachable
     *
     * Time complexity:
     * - Best case: O(s + d * log k), when the destination is reached in a single journey
     * - Worst case: O(s + j + t * log k), where s is the number of stations, j is the number of
     * registered journeys, t is the total number of stops of all journeys, and k is the max stops per journey
     */
    @Override
    public int getMinTransfers(String origin, String destination) {
        Station originStation = getStation(origin);
        Station destStation = getStation(destination);
        if (originStation == null || destStation == null) {
            return -1;
        }

        int dstIdx = destStation.getOrderInLine();
        int n = getStationCount();
        int[] journeysUsed = new int[n];
        for (int i = 0; i < n; i++) {
            journeysUsed[i] = -1;
        }
        int[] boardedFrom = new int[insertionCounter];
        for (int i = 0; i < insertionCounter; i++) {
            boardedFrom[i] = Integer.MAX_VALUE;
        }

        Queue<Station> queue = new QueueInArray<>(n);
        journeysUsed[originStation.getOrderInLine()] = 0;
        queue.enqueue(originStation);

        while (!queue.isEmpty()) {
            Station cur = queue.dequeue();
            int d = journeysUsed[cur.getOrderInLine()];
            Iterator<Journey> jIt = cur.departuresIterator();

            while (jIt.hasNext()) {
                Journey j = jIt.next();
                int jOrder = j.getInsertionOrder();
                int from = j.getStop(cur).getStopIndex();
                int alreadyFrom = boardedFrom[jOrder];
                if (from >= alreadyFrom) {
                    continue;
                }
                boardedFrom[jOrder] = from;

                int last = Math.min(alreadyFrom, j.getNumStops() - 1);
                for (int k = from + 1; k <= last; k++) {
                    Station st = j.getStopAt(k).getStation();
                    int idx = st.getOrderInLine();
                    if (journeysUsed[idx] == -1) {
                        journeysUsed[idx] = d + 1;
                        if (idx == dstIdx) {
                            return d;
                        }
                        queue.enqueue(st);
                    }
                }
            }
        }
        return -1;
    }

    /**
     * Retrieves a station by its name (case-insensitive).
     *
     * @param name the name of the station
     * @return the Station object, or null if not found
     *
     * Time complexity:
     * - Best case: O(1)
     * - Worst case: O(n) in case of hash collisions, where n is the number of stations
     */
    private Station getStation(String name) {
        if (name == null) {
            return null;
        }
        return stationsMap.get(name.toLowerCase());
    }

    /**
     * Serializes the network in a flat format: station names in line order,
     * the insertion counter and, for each journey, its identifier, insertion
     * order and stops (station index, arrival minutes, departure minutes).
     *
     * @param out the output stream
     * @throws IOException if an I/O error occurs
     *
     * Time complexity:
     * - Best case: O(s)
     * - Worst case: O(s + t), where s is the number of stations and t is the total number of stops
     */
    @Serial
    private void writeObject(ObjectOutputStream out) throws IOException {
        out.defaultWriteObject();

        out.writeInt(lineStations.size());
        Iterator<Station> sIt = lineStations.iterator();
        while (sIt.hasNext()) {
            out.writeUTF(sIt.next().getName());
        }

        out.writeInt(insertionCounter);
        out.writeInt(journeysMap.size());
        Iterator<Journey> jIt = journeysMap.values();
        while (jIt.hasNext()) {
            Journey j = jIt.next();
            out.writeUTF(j.getId());
            out.writeInt(j.getInsertionOrder());
            int numStops = j.getNumStops();
            out.writeInt(numStops);
            for (int k = 0; k < numStops; k++) {
                Stop stop = j.getStopAt(k);
                out.writeInt(stop.getStation().getOrderInLine());
                Time arr = stop.getArrivalTime();
                Time dep = stop.getDepartureTime();
                out.writeShort(arr == null ? -1 : arr.getMinutes());
                out.writeShort(dep == null ? -1 : dep.getMinutes());
            }
        }
    }

    /**
     * Rebuilds the network from the flat format written by writeObject.
     *
     * @param in the input stream
     * @throws IOException if an I/O error occurs
     * @throws ClassNotFoundException if a class cannot be found
     *
     * Time complexity:
     * - Best case: O(s)
     * - Worst case: O(s + t * (log d + log k)), where s is the number of stations, t is the total
     * number of stops, d is the max departures per station, and k is the max stops per journey
     */
    @Serial
    private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
        in.defaultReadObject();

        int numStations = in.readInt();
        lineStations = new SinglyLinkedList<>();
        stationsMap = new SepChainHashTable<>(Math.max(11, numStations));
        Station[] stations = new Station[numStations];
        for (int i = 0; i < numStations; i++) {
            String name = in.readUTF();
            Station st = new StationClass(name, i);
            lineStations.addLast(st);
            stationsMap.put(name.toLowerCase(), st);
            stations[i] = st;
        }

        insertionCounter = in.readInt();
        int numJourneys = in.readInt();
        journeysMap = new SepChainHashTable<>(Math.max(50, numJourneys));
        for (int i = 0; i < numJourneys; i++) {
            String id = in.readUTF();
            int order = in.readInt();
            int numStops = in.readInt();
            JourneyClass journey = new JourneyClass(id, order, numStops);
            for (int k = 0; k < numStops; k++) {
                int stationIdx = in.readInt();
                Time arr = Time.fromMinutes(in.readShort());
                Time dep = Time.fromMinutes(in.readShort());
                journey.addStop(new StopClass(stations[stationIdx], arr, dep, k));
                stations[stationIdx].addDeparture(journey);
            }
            journeysMap.put(id.toLowerCase(), journey);
        }
    }
}
