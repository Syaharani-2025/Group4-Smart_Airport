package airport;

/** Weighted adjacency lists for the airport. Names are case-sensitive. */
public class TerminalGraph {
    // Each location owns a linked list of outgoing edges.
    private static final class Location {
        final String name;
        Node<Edge> first;

        Location(String name) {
            this.name = name;
        }

        void connect(int destination, int minutes) {
            Node<Edge> node = new Node<>(new Edge(destination, minutes));
            node.setNext(first);
            first = node;
        }
    }

    public static final class Route {
        public final String path;
        public final long minutes;

        Route(String path, long minutes) {
            this.path = path;
            this.minutes = minutes;
        }

        @Override public String toString() {
            return path + " (" + minutes + " min)";
        }
    }

    private final MyHashMap<String, Integer> index = new MyHashMap<>();
    private Location[] places = new Location[8];
    private int count;

    public int locationCount() {
        return count;
    }

    public boolean hasLocation(String name) {
        return name != null && index.containsKey(name);
    }

    public boolean addLocation(String name) {
        if (name == null || name.isBlank() || index.containsKey(name)) return false;
        if (count == places.length) {
            Location[] larger = new Location[count * 2];
            for (int i = 0; i < count; i++) larger[i] = places[i];
            places = larger;
        }
        places[count] = new Location(name);
        index.put(name, count);
        count++;
        return true;
    }

    private int id(String name) {
        Integer result = index.get(name);
        if (result == null) throw new IllegalArgumentException("Unknown location " + name);
        return result;
    }

    /** Adds a two-way corridor. Duplicate routes and self-loops return false. */
    public boolean addRoute(String from, String to, int minutes) {
        int a = id(from);
        int b = id(to);
        if (minutes < 0) throw new IllegalArgumentException("Negative travel time");
        if (a == b) return false;
        for (Node<Edge> n = places[a].first; n != null; n = n.getNext()) {
            if (n.getData().to == b) return false;
        }
        places[a].connect(b, minutes);
        places[b].connect(a, minutes);
        return true;
    }

    public String adjacencyList() {
        StringBuilder map = new StringBuilder();
        for (int i = 0; i < count; i++) {
            if (i > 0) map.append(System.lineSeparator());
            map.append(places[i].name).append(" -> ");
            if (places[i].first == null) map.append("(no routes)");
            for (Node<Edge> n = places[i].first; n != null; n = n.getNext()) {
                Edge e = n.getData();
                map.append(places[e.to].name).append(" (").append(e.minutes).append(" min)");
                if (n.getNext() != null) map.append(", ");
            }
        }
        return map.toString();
    }

    public void displayMap() {
        System.out.println(adjacencyList());
    }

    /**
     * Dijkstra with a linear minimum search. O(V^2 + E) time, O(V) extra space.
     * An unknown location is invalid. Two disconnected locations return null.
     */
    public Route shortestPath(String from, String to) {
        int start = id(from);
        int goal = id(to);
        long[] distance = new long[count];   // Best total time discovered so far.
        int[] previous = new int[count];     // Where we came from on that route.
        boolean[] settled = new boolean[count]; // True when the time is final.
        for (int i = 0; i < count; i++) {
            distance[i] = Long.MAX_VALUE;
            previous[i] = -1;
        }
        distance[start] = 0;

        // Dijkstra. Each pass settles one more reachable location.
        for (int round = 0; round < count; round++) {
            int u = -1;
            for (int i = 0; i < count; i++) {
                if (settled[i] || distance[i] == Long.MAX_VALUE) continue;
                if (u == -1 || distance[i] < distance[u]) u = i;
            }
            if (u == -1) break; // No other location is reachable.
            settled[u] = true;
            if (u == goal) break; // Only stop once the destination is settled.

            for (Node<Edge> n = places[u].first; n != null; n = n.getNext()) {
                Edge e = n.getData();
                int v = e.to;
                if (settled[v]) continue;
                long candidate = distance[u] + e.minutes;
                if (candidate < distance[v]) {
                    distance[v] = candidate;
                    previous[v] = u;
                }
            }
        }
        if (!settled[goal]) return null;

        // Follow previous[] backwards, then print the stops in travel order.
        int[] reverse = new int[count];
        int length = 0;
        for (int i = goal; i != -1; i = previous[i]) reverse[length++] = i;
        StringBuilder path = new StringBuilder();
        for (int i = length - 1; i >= 0; i--) {
            if (i < length - 1) path.append(" -> ");
            path.append(places[reverse[i]].name);
        }
        return new Route(path.toString(), distance[goal]);
    }

    /** A view of the three bag fields needed for routing. */
    public record BagTag(String flightNumber, String gate, String status) {}

    @FunctionalInterface
    public interface BagReader<B> {
        BagTag read(B bag);
    }

    public record RoutingResult(Route route, int moved) {}

    /**
     * Menu 5. Move this boarding flight's waiting bags to its gate queue.
     * Both queues preserve FIFO order. Menu 6 handles loading and status changes.
     * A disconnected gate returns (null, 0) without modifying either queue.
     * The reader must only inspect the bag and must leave the queues alone.
     */
    public <B> RoutingResult routeBaggage(String from, String flightNumber,
            String flightStatus, String gate, MyQueue<B> waiting,
            MyQueue<B> ready, BagReader<B> reader) {
        if (flightNumber == null || flightNumber.isBlank()) {
            throw new IllegalArgumentException("Missing flight number");
        }
        if (!"Boarding".equals(flightStatus)) {
            throw new IllegalArgumentException("Flight must be Boarding");
        }
        if (waiting == null || ready == null || waiting == ready || reader == null) {
            throw new IllegalArgumentException("Supply two separate queues and a bag reader");
        }
        Route route = shortestPath(from, gate);
        if (route == null) return new RoutingResult(null, 0);

        // Read all tags before moving any bags. Rotate the queue to avoid
        // repeated indexed lookups on its linked list.
        int total = waiting.size();
        boolean[] eligible = new boolean[total];
        int scanned = 0;
        try {
            while (scanned < total) {
                B bag = waiting.peek();
                BagTag tag = bag == null ? null : reader.read(bag);
                if (tag == null) throw new IllegalArgumentException("Missing bag or tag");
                eligible[scanned] = flightNumber.equals(tag.flightNumber())
                        && gate.equals(tag.gate()) && "Waiting".equals(tag.status());
                waiting.enqueue(waiting.dequeue());
                scanned++;
            }
        } finally {
            // Complete the rotation even if reading a tag failed halfway.
            while (scanned < total) {
                waiting.enqueue(waiting.dequeue());
                scanned++;
            }
        }

        // Visit each original bag exactly once, including when none match.
        int moved = 0;
        for (int i = 0; i < total; i++) {
            B bag = waiting.dequeue();
            if (eligible[i]) {
                ready.enqueue(bag);
                moved++;
            } else {
                waiting.enqueue(bag);
            }
        }
        return new RoutingResult(route, moved);
    }
}
