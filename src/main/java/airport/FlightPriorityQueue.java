package airport;

/** Waiting flights kept in dispatch order, built on MyLinkedList. */
public class FlightPriorityQueue {

    private final MyLinkedList<Flight> list = new MyLinkedList<>();

    /**
     * Ordered insertion, O(n). Each waiting flight is moved from the front to
     * the back once, and the new one is slotted in before the first less urgent
     * flight. Flights that tie keep the order they were added.
     */
    public void add(Flight flight) {
        int count = list.size();
        boolean placed = false;
        for (int i = 0; i < count; i++) {
            Flight current = list.removeFirst();
            if (!placed && flight.isMoreUrgentThan(current)) {
                list.addLast(flight);
                placed = true;
            }
            list.addLast(current);
        }
        if (!placed) {
            list.addLast(flight);
        }
    }

    /** Removes and returns the most urgent flight, or null if empty. O(1). */
    public Flight poll() {
        return list.removeFirst();
    }

    /** Returns the most urgent flight without removing it, or null if empty. */
    public Flight peek() {
        return list.peekFirst();
    }

    /** Removes a flight by number (for cancelling). Returns it, or null. O(n). */
    public Flight remove(String flightNumber) {
        Flight removed = null;
        int count = list.size();
        for (int i = 0; i < count; i++) {
            Flight current = list.removeFirst();
            if (removed == null && current.getFlightNumber().equalsIgnoreCase(flightNumber)) {
                removed = current;
            } else {
                list.addLast(current);
            }
        }
        return removed;
    }

    public boolean isEmpty() { return list.isEmpty(); }

    public int size() { return list.size(); }
}
