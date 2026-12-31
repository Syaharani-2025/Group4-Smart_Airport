package airport;

/** One flight: details, priority and status. */
public class Flight {
    public static final int URGENT = 1;
    public static final int NORMAL = 2;

    private final String flightNumber;
    private final String destination;
    private final int departureTime; // 24-hour HHMM, e.g. 930 or 1430
    private final int priority;      // URGENT or NORMAL
    private final String gate;       // name of a terminal location
    private String status;           // Waiting, Boarding, Departed, Cancelled

    public Flight(String flightNumber, String destination, int departureTime,
                  int priority, String gate) {
        // Same form as Passenger uses, so lookups by flight number match.
        this.flightNumber = flightNumber.trim().toUpperCase();
        this.destination = destination;
        this.departureTime = departureTime;
        this.priority = priority;
        this.gate = gate;
        this.status = "Waiting";
    }

    public String getFlightNumber() { return flightNumber; }
    public String getDestination()  { return destination; }
    public int getDepartureTime()   { return departureTime; }
    public int getPriority()        { return priority; }
    public String getGate()         { return gate; }
    public String getStatus()       { return status; }
    public void setStatus(String status) { this.status = status; }

    /** True if this flight should be dispatched before the other one. */
    public boolean isMoreUrgentThan(Flight other) {
        if (priority != other.priority) {
            return priority < other.priority;
        }
        return departureTime < other.departureTime;
    }

    @Override
    public String toString() {
        String time = "" + departureTime;
        while (time.length() < 4) {
            time = "0" + time;
        }
        return flightNumber + " | " + destination + " | " + time
                + " | priority " + priority + " | gate " + gate + " | " + status;
    }
}
