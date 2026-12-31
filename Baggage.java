/**
 * Baggage - stores the details of one baggage item.
 *
 * Required fields (project brief 3.3):
 *   Baggage ID (unique), owner (Passenger ID), flight number,
 *   destination gate, weight in kg, status (Waiting, Loaded, Delivered).
 */
public class Baggage {

    /** The three states a bag can be in. */
    public enum Status {
        WAITING("Waiting"),     // checked in, waiting in the queue to be routed
        LOADED("Loaded"),       // pushed onto the aircraft hold stack
        DELIVERED("Delivered"); // flight departed / bag reached destination

        private final String label;

        Status(String label) { this.label = label; }

        @Override
        public String toString() { return label; }
    }

    private final String baggageId;     // unique, e.g. "B001"
    private final String ownerId;       // Passenger ID this bag belongs to
    private String flightNumber;        // flight it must be loaded onto
    private String destinationGate;     // gate it must be routed to
    private double weight;              // in kg
    private Status status;

    public Baggage(String baggageId, String ownerId, String flightNumber,
                   String destinationGate, double weight) {
        if (baggageId == null || baggageId.trim().isEmpty()) {
            throw new IllegalArgumentException("Baggage ID cannot be empty.");
        }
        if (weight < 0) {
            throw new IllegalArgumentException("Weight cannot be negative.");
        }
        this.baggageId = baggageId.trim().toUpperCase();
        this.ownerId = ownerId.trim().toUpperCase();
        this.flightNumber = flightNumber.trim().toUpperCase();
        this.destinationGate = destinationGate;
        this.weight = weight;
        this.status = Status.WAITING;   // every new bag starts as Waiting
    }

    // ---------- Getters ----------
    public String getBaggageId()       { return baggageId; }
    public String getOwnerId()         { return ownerId; }
    public String getFlightNumber()    { return flightNumber; }
    public String getDestinationGate() { return destinationGate; }
    public double getWeight()          { return weight; }
    public Status getStatus()          { return status; }

    // ---------- Setters ----------
    public void setStatus(Status status)                { this.status = status; }
    public void setFlightNumber(String flightNumber)    { this.flightNumber = flightNumber.trim().toUpperCase(); }
    public void setDestinationGate(String gate)         { this.destinationGate = gate; }
    public void setWeight(double weight) {
        if (weight < 0) {
            throw new IllegalArgumentException("Weight cannot be negative.");
        }
        this.weight = weight;
    }

    /** Column titles that line up with toString(). */
    public static String header() {
        return String.format("%-8s %-10s %-10s %-12s %-10s %-10s",
                "Bag ID", "Owner", "Flight", "Gate", "Weight", "Status");
    }

    @Override
    public String toString() {
        return String.format("%-8s %-10s %-10s %-12s %-10s %-10s",
                baggageId, ownerId, flightNumber, destinationGate,
                String.format("%.1f kg", weight), status);
    }

    /** Two bags are the same if they have the same ID. */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Baggage)) return false;
        return baggageId.equals(((Baggage) o).baggageId);
    }

    @Override
    public int hashCode() {
        return baggageId.hashCode();
    }
}
