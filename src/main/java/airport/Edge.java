package airport;

/** One outgoing corridor. Its source is the location that owns the list. */
public final class Edge {
    public final int to;       // Index of the next location in TerminalGraph.
    public final int minutes;

    public Edge(int to, int minutes) {
        if (to < 0) throw new IllegalArgumentException("Negative location index");
        if (minutes < 0) throw new IllegalArgumentException("Negative travel time");
        this.to = to;
        this.minutes = minutes;
    }
}
