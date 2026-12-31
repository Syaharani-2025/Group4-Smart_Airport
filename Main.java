import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Scanner;

/**
 * Main - console menu for the Smart Airport Baggage & Flight Dispatch System.
 *
 * Main reads all keyboard input and passes it to AirportSystem.
 * The "View data" (option 3) and "Search" (option 10) features are
 * implemented here, using the HashMaps and queue exposed by AirportSystem.
 */
public class Main {

    private static final Scanner sc = new Scanner(System.in);
    private static AirportSystem system;

    public static void main(String[] args) {
        system = new AirportSystem();
        system.loadSampleData();   // preset locations, routes and flights

        System.out.println("==============================================");
        System.out.println("  SMART AIRPORT BAGGAGE & FLIGHT DISPATCH");
        System.out.println("==============================================");

        boolean running = true;
        while (running) {
            printMainMenu();
            int choice = readInt("Enter choice: ", 1, 11);
            System.out.println();
            try {
                switch (choice) {
                    case 1:  manageLocationsMenu(); break;
                    case 2:  checkInPassenger();    break;
                    case 3:  viewMenu();            break;
                    case 4:  system.dispatchNextFlight(); break;
                    case 5:  system.routeBaggage(readText("Flight number: ").toUpperCase()); break;
                    case 6:  loadMenu();            break;
                    case 7:  system.departFlight(readText("Flight number: ").toUpperCase()); break;
                    case 8:  cancelMenu();          break;
                    case 9:  system.undo();         break;
                    case 10: searchMenu();          break;
                    case 11: running = false;       break;
                }
            } catch (RuntimeException e) {
                // Keeps the program running if any operation fails
                System.out.println("Error: " + e.getMessage());
            }
            System.out.println();
        }
        System.out.println("Goodbye!");
        sc.close();
    }

    private static void printMainMenu() {
        System.out.println("---------------- MAIN MENU ----------------");
        System.out.println(" 1. Manage locations and routes");
        System.out.println(" 2. Check in a passenger");
        System.out.println(" 3. View passengers / flights / baggage");
        System.out.println(" 4. Assign next flight for departure (priority)");
        System.out.println(" 5. Route baggage to a gate (shortest path)");
        System.out.println(" 6. Load / unload baggage (stack)");
        System.out.println(" 7. Depart a flight");
        System.out.println(" 8. Cancel flight / remove passenger");
        System.out.println(" 9. Undo last operation");
        System.out.println("10. Search (passenger / flight)");
        System.out.println("11. Exit");
    }

    // =================================================================
    //  Option 1 - Manage locations and routes  (calls TerminalGraph via AirportSystem)
    // =================================================================
    private static void manageLocationsMenu() {
        System.out.println("1. Add a location");
        System.out.println("2. Add a route");
        System.out.println("3. Display terminal map");
        System.out.println("4. Back");
        int c = readInt("Enter choice: ", 1, 4);
        switch (c) {
            case 1:
                system.addLocation(readText("Location name: "));
                break;
            case 2:
                String from = readText("From location: ");
                String to = readText("To location: ");
                int time = readInt("Travel time (minutes): ", 1, Integer.MAX_VALUE);
                system.addRoute(from, to, time);
                break;
            case 3:
                system.displayMap();
                break;
            default:
                break;
        }
    }

    // =================================================================
    //  Option 2 - Check in  (Main collects input, AirportSystem does the work)
    // =================================================================
    private static void checkInPassenger() {
        String id = readText("Passenger ID: ").toUpperCase();
        String name = readText("Passenger name: ");
        String flightNo = readText("Flight number: ").toUpperCase();
        int bags = readInt("Number of baggage items: ", 0, 10);
        double[] weights = new double[bags];
        for (int i = 0; i < bags; i++) {
            weights[i] = readDouble("  Weight of bag " + (i + 1) + " (kg): ", 0.1, 50.0);
        }
        system.checkInPassenger(id, name, flightNo, weights);
    }

    // =================================================================
    //  Option 6 / 8 - small sub-menus
    // =================================================================
    private static void loadMenu() {
        System.out.println("1. Load baggage onto aircraft");
        System.out.println("2. Unload last bag");
        System.out.println("3. Back");
        int c = readInt("Enter choice: ", 1, 3);
        if (c == 3) return;
        String flightNo = readText("Flight number: ").toUpperCase();
        if (c == 1) system.loadBaggage(flightNo);
        else        system.unloadLastBag(flightNo);
    }

    private static void cancelMenu() {
        System.out.println("1. Cancel a flight");
        System.out.println("2. Remove a passenger");
        System.out.println("3. Back");
        int c = readInt("Enter choice: ", 1, 3);
        if (c == 1) system.cancelFlight(readText("Flight number: ").toUpperCase());
        else if (c == 2) system.removePassenger(readText("Passenger ID: ").toUpperCase());
    }

    // =================================================================
    //  Option 3 - VIEW DATA
    // =================================================================
    private static void viewMenu() {
        System.out.println("1. All passengers (check-in order)");
        System.out.println("2. All passengers (by Passenger ID)");
        System.out.println("3. All flights");
        System.out.println("4. Flights by status");
        System.out.println("5. Baggage waiting to be loaded");
        System.out.println("6. Back");
        int c = readInt("Enter choice: ", 1, 6);
        System.out.println();
        switch (c) {
            case 1: viewPassengers(BY_CHECK_IN); break;
            case 2: viewPassengers(BY_ID);       break;
            case 3: viewAllFlights();            break;
            case 4: viewFlightsByStatus(chooseStatus()); break;
            case 5: viewWaitingBaggage();        break;
            default: break;
        }
    }

    // Sort orders for passengers
    private static final Comparator<Passenger> BY_CHECK_IN =
            (a, b) -> Integer.compare(a.getCheckInSeq(), b.getCheckInSeq());
    private static final Comparator<Passenger> BY_ID =
            (a, b) -> a.getPassengerId().compareTo(b.getPassengerId());

    /** Copies passengers out of the HashMap, sorts them, then prints. */
    private static void viewPassengers(Comparator<Passenger> order) {
        HashMap<String, Passenger> map = system.getPassengers();
        if (map.isEmpty()) {
            System.out.println("No passengers checked in.");
            return;
        }
        Passenger[] list = map.values().toArray(new Passenger[0]);
        insertionSort(list, order);   // HashMap has no order, so we sort

        System.out.println(Passenger.header());
        printLine(62);
        for (Passenger p : list) {
            System.out.println(p);
        }
        System.out.println("Total passengers: " + list.length);
    }

    private static void viewAllFlights() {
        Flight[] list = sortedFlights(system.getFlights().values());
        if (list.length == 0) {
            System.out.println("No flights in the system.");
            return;
        }
        for (Flight f : list) {
            System.out.println(f);
        }
        System.out.println("Total flights: " + list.length);
    }

    private static void viewFlightsByStatus(String status) {
        int count = 0;
        for (Flight f : sortedFlights(system.getFlights().values())) {
            if (statusMatches(f, status)) {
                System.out.println(f);
                count++;
            }
        }
        if (count == 0) System.out.println("No " + status + " flights.");
        else            System.out.println(count + " " + status + " flight(s).");
    }

    /**
     * Shows every bag in the waiting queue WITHOUT losing any of them.
     * Each bag is dequeued, printed and enqueued again. After size()
     * rounds every bag is back in its original position (FIFO order kept).
     */
    private static void viewWaitingBaggage() {
        MyQueue<Baggage> queue = system.getWaitingBaggage();
        if (queue.isEmpty()) {
            System.out.println("No baggage waiting.");
            return;
        }
        int n = queue.size();
        double totalWeight = 0;
        System.out.println("(Front of queue = next bag to be routed)");
        System.out.println(Baggage.header());
        printLine(66);
        for (int i = 0; i < n; i++) {
            Baggage b = queue.dequeue();
            System.out.println(b);
            totalWeight += b.getWeight();
            queue.enqueue(b);   // put it back at the rear
        }
        System.out.printf("Bags waiting: %d   Total weight: %.1f kg%n", n, totalWeight);
    }

    // =================================================================
    //  Option 10 - SEARCH
    // =================================================================
    private static void searchMenu() {
        System.out.println("1. Passenger by Passenger ID");
        System.out.println("2. Passengers by name");
        System.out.println("3. Passengers by flight number");
        System.out.println("4. Flight by flight number");
        System.out.println("5. Flights by status");
        System.out.println("6. Back");
        int c = readInt("Enter choice: ", 1, 6);
        System.out.println();
        switch (c) {
            case 1: searchPassengerById(readText("Passenger ID: "));       break;
            case 2: searchPassengersByName(readText("Name (or part of it): ")); break;
            case 3: searchPassengersByFlight(readText("Flight number: "));   break;
            case 4: searchFlightByNumber(readText("Flight number: "));       break;
            case 5: viewFlightsByStatus(chooseStatus());                     break;
            default: break;
        }
    }

    /** O(1) average - direct HashMap lookup by key. */
    private static void searchPassengerById(String id) {
        Passenger p = system.getPassengers().get(id.trim().toUpperCase());
        if (p == null) {
            System.out.println("No passenger with ID " + id.toUpperCase() + ".");
        } else {
            System.out.println(Passenger.header());
            System.out.println(p);
        }
    }

    /** O(n) - linear scan; matches any part of the name, ignoring case. */
    private static void searchPassengersByName(String keyword) {
        String key = keyword.trim().toLowerCase();
        Passenger[] list = system.getPassengers().values().toArray(new Passenger[0]);
        insertionSort(list, BY_CHECK_IN);
        int count = 0;
        for (Passenger p : list) {
            if (p.getName().toLowerCase().contains(key)) {
                if (count == 0) System.out.println(Passenger.header());
                System.out.println(p);
                count++;
            }
        }
        System.out.println(count == 0 ? "No passenger name contains \"" + keyword + "\"."
                                      : count + " passenger(s) found.");
    }

    /** O(n) - linear scan over all passengers. */
    private static void searchPassengersByFlight(String flightNo) {
        String key = flightNo.trim().toUpperCase();
        Passenger[] list = system.getPassengers().values().toArray(new Passenger[0]);
        insertionSort(list, BY_CHECK_IN);
        int count = 0;
        for (Passenger p : list) {
            if (p.getFlightNumber().equals(key)) {
                if (count == 0) System.out.println(Passenger.header());
                System.out.println(p);
                count++;
            }
        }
        System.out.println(count == 0 ? "No passengers booked on " + key + "."
                                      : count + " passenger(s) on " + key + ".");
    }

    /** O(1) average - direct HashMap lookup by key. */
    private static void searchFlightByNumber(String flightNo) {
        Flight f = system.getFlights().get(flightNo.trim().toUpperCase());
        System.out.println(f == null ? "No flight " + flightNo.toUpperCase() + "." : f.toString());
    }

    // =================================================================
    //  Helpers
    // =================================================================

    /** Insertion sort - simple, stable, fine for the small lists here. O(n^2). */
    private static <T> void insertionSort(T[] arr, Comparator<T> cmp) {
        for (int i = 1; i < arr.length; i++) {
            T key = arr[i];
            int j = i - 1;
            while (j >= 0 && cmp.compare(arr[j], key) > 0) {
                arr[j + 1] = arr[j];
                j--;
            }
            arr[j + 1] = key;
        }
    }

    private static Flight[] sortedFlights(Collection<Flight> flights) {
        Flight[] list = flights.toArray(new Flight[0]);
        insertionSort(list, (a, b) -> a.getFlightNumber().compareTo(b.getFlightNumber()));
        return list;
    }

    /** Works whether Flight's status is an enum (WAITING) or a String ("Waiting"). */
    private static boolean statusMatches(Flight f, String status) {
        return String.valueOf(f.getStatus()).equalsIgnoreCase(status);
    }

    private static String chooseStatus() {
        System.out.println("1. Waiting  2. Boarding  3. Departed  4. Cancelled");
        int s = readInt("Status: ", 1, 4);
        String[] names = {"Waiting", "Boarding", "Departed", "Cancelled"};
        return names[s - 1];
    }

    private static void printLine(int length) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) sb.append('-');
        System.out.println(sb);
    }

    // ---------- Safe input (never crashes on bad typing) ----------

    private static String readText(String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = sc.nextLine().trim();
            if (!s.isEmpty()) return s;
            System.out.println("Input cannot be empty.");
        }
    }

    private static int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String s = sc.nextLine().trim();
            try {
                int v = Integer.parseInt(s);
                if (v >= min && v <= max) return v;
            } catch (NumberFormatException ignored) { }
            System.out.println("Please enter a whole number from " + min
                    + (max == Integer.MAX_VALUE ? " upwards." : " to " + max + "."));
        }
    }

    private static double readDouble(String prompt, double min, double max) {
        while (true) {
            System.out.print(prompt);
            String s = sc.nextLine().trim();
            try {
                double v = Double.parseDouble(s);
                if (v >= min && v <= max) return v;
            } catch (NumberFormatException ignored) { }
            System.out.println("Please enter a number from " + min + " to " + max + ".");
        }
    }
}
