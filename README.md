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
| Custom Linked List | Base of the queue and stacks | Grows as needed |
| Queue (FIFO) | Baggage waiting to be routed | First checked in, first routed |
| Stack (LIFO) | Baggage loading and undo history | Last in, first out |
| Priority Queue (ordered linked list) | Waiting flights | Most urgent flight stays at the front |
| HashMap | Passengers, flights, locations | O(1) average lookup |
| Graph (adjacency list) | Terminal map | Stores locations and weighted routes |

**Shortest path:** Dijkstra's algorithm, because routes have travel times. It repeatedly visits the closest unvisited location and updates the distances to its neighbours. Time complexity is O((V + E) log V) with a binary heap.

## 📁 Classes

| Class | Purpose |
|---|---|
| `Node` | One element of the linked list |
| `MyLinkedList` | Custom generic linked list |
| `MyQueue` | Queue built on `MyLinkedList` |
| `MyStack` | Stack built on `MyLinkedList` |
| `Edge` | Neighbouring location and travel time |
| `TerminalGraph` | Terminal map and shortest path |
| `Passenger` | Passenger details |
| `Baggage` | Baggage details and status |
| `Flight` | Flight details, priority and status |
| `FlightPriorityQueue` | Orders waiting flights |
| `Operation` | Record of an action for undo |
| `AirportSystem` | Main system logic |
| `Main` | Console menu |

## 🚀 How to Run

Requirements: JDK `[version]`

1. Open the project in your IDE (NetBeans, IntelliJ or Eclipse).
2. Run `Main.java`.
3. Choose an option from the menu. Enter `11` to exit.

## 👥 Team and Task Distribution

| No | Name | Matric Number | Classes | Features |
|---|---|---|---|---|
| 1 | NABILLA DINDA SYAHARANI (Leader) | 25062116 | `AirportSystem`, `Operation`, `MyStack` | Check-in, load and unload baggage, cancel flight, remove passenger, undo, integration |
| 2 | HANIS NABILA BINTI ABDUL HALIM | 24055781 | `Node`, `MyLinkedList`, `MyQueue` | Linked list and baggage queue |
| 3 | CHOW YUET MUN | 25067560 | `Passenger`, `Baggage`, `Main` | View data, search |
| 4 | YEONG CHEE YAW (Desmond) | 23005020 | `Flight`, `FlightPriorityQueue` | Dispatch and depart flight |
| 5 | ZUHAER ASHFAQ AHSAN | 25081290 | `Edge`, `TerminalGraph` | Manage routes, shortest path, route baggage |

Everyone tests their own part, prepares their own slides and presents it in the 5-minute video.
