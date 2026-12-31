/*
 * Passenger - stores the details of one checked-in passenger.
 * Passenger ID (unique), name, flight number, number of baggage items, check-in time (stored as a simple sequence number)
 */

public class Passenger {

    private final String passengerId;   
    private String name;
    private String flightNumber;        
    private int numBaggage;             
    private final int checkInSeq;       

    public Passenger(String passengerId, String name, String flightNumber, int numBaggage, int checkInSeq) {
        if (passengerId == null || passengerId.trim().isEmpty()) {
            throw new IllegalArgumentException("Passenger ID cannot be empty.");
        }
        if (numBaggage < 0) {
            throw new IllegalArgumentException("Number of baggage cannot be negative.");
        }
        this.passengerId = passengerId.trim().toUpperCase();
        this.name = name.trim();
        this.flightNumber = flightNumber.trim().toUpperCase();
        this.numBaggage = numBaggage;
        this.checkInSeq = checkInSeq;
    }

    // Getters
    public String getPassengerId()  { return passengerId; }
    public String getName()         { return name; }
    public String getFlightNumber() { return flightNumber; }
    public int getNumBaggage()      { return numBaggage; }
    public int getCheckInSeq()      { return checkInSeq; }

    // Setters 
    public void setName(String name)                 { this.name = name.trim(); }
    public void setFlightNumber(String flightNumber) { this.flightNumber = flightNumber.trim().toUpperCase(); }
    public void setNumBaggage(int numBaggage) {
        if (numBaggage < 0) {
            throw new IllegalArgumentException("Number of baggage cannot be negative.");
        }
        this.numBaggage = numBaggage;
    }

    public static String header() {
        return String.format("%-10s %-22s %-10s %-6s %-8s",
                "ID", "Name", "Flight", "Bags", "Check-in");
    }

    @Override
    public String toString() {
        return String.format("%-10s %-22s %-10s %-6d #%-7d",
                passengerId, name, flightNumber, numBaggage, checkInSeq);
    }

    //Two passengers are the same if they have the same ID
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Passenger)) return false;
        return passengerId.equals(((Passenger) o).passengerId);
    }

    @Override
    public int hashCode() {
        return passengerId.hashCode();
    }
}
