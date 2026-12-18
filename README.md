<div align="center">

# ✈️ Smart Airport Baggage & Flight Dispatch System

**WIA1002 Data Structure · Group 4 · Semester I 2026/2027**

![Java](https://img.shields.io/badge/Java-Console_App-orange)
![Status](https://img.shields.io/badge/Status-In_Progress-yellow)

</div>

---

## 📖 Overview

A console-based Java program that simulates airport ground operations, from passenger check-in to flight departure.

```mermaid
flowchart LR
    A[🧳 Check-in] --> B[🛫 Dispatch flight]
    B --> C[🗺️ Route baggage]
    C --> D[📦 Load baggage]
    D --> E[✅ Depart]
```

## ✨ Features

1. Manage terminal locations and routes
2. Check in passengers and their baggage
3. View passengers, flights and waiting baggage
4. Dispatch the next flight by priority, then departure time
5. Route baggage to a gate using the shortest path
6. Load and unload baggage
7. Depart a flight and free its gate
8. Cancel a flight or remove a passenger
9. Undo the last operation
10. Search passengers and flights

## 🧱 Data Structures

| Structure | Used for | Why it fits |
|---|---|---|
| Custom Linked List (`MyLinkedList`) | Base of the queue, stack, hash map and priority queue | Grows as needed |
| Queue (FIFO) | Baggage waiting to be routed | First checked in, first routed |
| Stack (LIFO) | Baggage loading and undo history | Last in, first out |
| Priority Queue (ordered linked list) | Waiting flights | Most urgent flight stays at the front |
| Custom HashMap (`MyHashMap`) | Passengers, flights, terminal locations | O(1) average lookup |
| Graph (adjacency list) | Terminal map | Stores locations and weighted routes |

**No `import` statements are used.** Every structure above is built manually, including the HashMap and the keyboard input.

**Shortest path:** Dijkstra's algorithm, because routes have travel times. It repeatedly visits the closest unvisited location and updates the distances to its neighbours. Time complexity is O(V²) in our implementation, because each round scans all locations to find the closest unvisited one. (A binary heap would give O((V + E) log V), but our terminal map is small.)

## 📁 Classes

| Class | Purpose |
|---|---|
| `Node` | One element of the linked list |
| `MyLinkedList` | Custom generic linked list |
| `MyQueue` | Queue built on `MyLinkedList` |
| `MyStack` | Stack built on `MyLinkedList` |
| `MyHashMap` | Custom hash map (key to value lookup) |
| `Edge` | Neighbouring location and travel time |
| `TerminalGraph` | Terminal map and shortest path |
| `Passenger` | Passenger details |
| `Baggage` | Baggage details and status |
| `Flight` | Flight details, priority and status |
| `FlightPriorityQueue` | Orders waiting flights |
| `Operation` | Record of an action for undo |
| `AirportSystem` | Main system logic |
| `Main` | Console menu |

## 🗺️ Class Diagram

```mermaid
flowchart TB
    Main["<b>Main</b><br/>console menu"] --> AS["<b>AirportSystem</b><br/>all menu logic"]

    subgraph DS["Custom data structures (no imports)"]
        direction TB
        Node["Node"] --> LL["MyLinkedList"]
        LL --> Queue["MyQueue<br/>FIFO"]
        LL --> Stack["MyStack<br/>LIFO"]
        LL --> Map["MyHashMap"]
        LL --> PQ["FlightPriorityQueue"]
    end

    subgraph Model["Data classes"]
        direction TB
        Passenger["Passenger"]
        Baggage["Baggage<br/>status: Waiting / Loaded / Delivered"]
        Flight["Flight<br/>status: Waiting / Boarding / Departed / Cancelled"]
        Operation["Operation<br/>undo record"]
    end

    subgraph Terminal["Terminal map"]
        direction TB
        Edge["Edge"] --> TG["TerminalGraph<br/>Dijkstra"]
    end

    AS --> DS
    AS --> Model
    AS --> Terminal

    Queue -->|stores| Baggage
    Stack -->|stores| Baggage
    Stack -->|undo history| Operation
    PQ -->|orders| Flight
    Map -->|lookup by ID| Passenger
    Map -->|lookup by number| Flight
    Map -->|adjacency list| TG
    Baggage -->|owner ID| Passenger
    Baggage -->|flight number| Flight
    Passenger -->|flight number| Flight

    classDef foundation fill:#dbeafe,stroke:#2563eb,color:#000
    classDef data fill:#dcfce7,stroke:#16a34a,color:#000
    classDef mapcls fill:#ffedd5,stroke:#ea580c,color:#000
    classDef control fill:#ede9fe,stroke:#7c3aed,color:#000
    class Node,LL,Queue,Stack,Map,PQ foundation
    class Passenger,Baggage,Flight,Operation data
    class Edge,TG mapcls
    class Main,AS control
    style DS fill:#f8fafc,stroke:#94a3b8,color:#000
    style Model fill:#f8fafc,stroke:#94a3b8,color:#000
    style Terminal fill:#f8fafc,stroke:#94a3b8,color:#000
```

**Status values:** Baggage is `Waiting`, `Loaded` or `Delivered`. Flight is `Waiting`, `Boarding`, `Departed` or `Cancelled`. Flight priority is `1` (Urgent) or `2` (Normal).

## 🚀 How to Run

Requirements: JDK 8 or higher (the exact version is set in `pom.xml`)

1. Open the project in your IDE (NetBeans, IntelliJ or Eclipse).
2. Run `Main.java`.
3. Choose an option from the menu. Enter `11` to exit.

**Quick demo:** choose `1`, then `5` (Load sample data) to get a ready-made terminal map and four flights. Then check in a few passengers and follow menus 4 to 7.

## 👥 Team and Task Distribution

| No | Name | Matric Number | Classes | Features |
|---|---|---|---|---|
| 1 | NABILLA DINDA SYAHARANI | 25062116 | `AirportSystem`, `Operation`, `MyStack` | Check-in, load and unload baggage, cancel flight, remove passenger, undo, integration |
| 2 | HANIS NABILA BINTI ABDUL HALIM | 24055781 | `Node`, `MyLinkedList`, `MyQueue` | Linked list and baggage queue |
| 3 | CHOW YUET MUN | 25067560 | `Passenger`, `Baggage`, `Main`, `MyHashMap` | View data, search, hash map lookups |
| 4 | YEONG CHEE YAW | 23005020 | `Flight`, `FlightPriorityQueue` | Dispatch and depart flight |
| 5 | ZUHAER ASHFAQ AHSAN | 25081290 | `Edge`, `TerminalGraph` | Manage routes, shortest path, route baggage |

The feature logic for all menu options lives in `AirportSystem` (maintained by Dinda). Everyone tests their own part, prepares their own slides and presents it in the 5-minute video.
