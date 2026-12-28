/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package airport;

public class MyQueue<E> {

    private MyLinkedList<E> list;

    public MyQueue() {
        list = new MyLinkedList<>();
    }

    /** Adds to the back of the queue. O(1) */
    public void enqueue(E data) {
        list.addLast(data);
    }

    /** Removes and returns the front of the queue, or null if empty. O(1) */
    public E dequeue() {
        return list.removeFirst();
    }

    /** Returns the front of the queue without removing it, or null if empty. O(1) */
    public E peek() {
        return list.peekFirst();
    }

    public boolean isEmpty() {
        return list.isEmpty();
    }

    public int size() {
        return list.size();
    }

    /**
     * Returns the element at position index (0 = front) without removing it.
     * For viewing / searching waiting baggage. O(n)
     */
    public E get(int index) {
        return list.get(index);
    }

    /**
     * Removes a specific element from anywhere in the queue (uses equals()).
     * For cancel flight / remove passenger / undo check-in. O(n)
     */
    public boolean remove(E data) {
        return list.remove(data);
    }

    public boolean contains(E data) {
        return list.contains(data);
    }

    public void clear() {
        list.clear();
    }

    /** Shows the queue from front to back, like [a, b, c]. */
    @Override
    public String toString() {
        return list.toString();
    }
}

