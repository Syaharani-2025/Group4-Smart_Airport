package airport;

public class MyLinkedList<E> {

    private Node<E> head;
    private Node<E> tail;
    private int size;

    public MyLinkedList() {
        head = null;
        tail = null;
        size = 0;
    }

    // ---------- Adding ----------

    // Adds to the back. Same as addLast. O(1)
    public void add(E data) {
        addLast(data);
    }

    // Adds to the front. Used by MyStack (push). O(1)
    public void addFirst(E data) {
        Node<E> newNode = new Node<>(data);
        if (isEmpty()) {
            head = newNode;
            tail = newNode;
        } else {
            newNode.setNext(head);
            head = newNode;
        }
        size++;
    }

    // Adds to the back. Used by MyQueue (enqueue). O(1)
    public void addLast(E data) {
        Node<E> newNode = new Node<>(data);
        if (isEmpty()) {
            head = newNode;
            tail = newNode;
        } else {
            tail.setNext(newNode);
            tail = newNode;
        }
        size++;
    }

    // Inserts at a position (0 = front, size = back). O(n)
    // Returns false if the index is out of range.
    public boolean add(int index, E data) {
        if (index < 0 || index > size) {
            return false;
        }
        if (index == 0) {
            addFirst(data);
            return true;
        }
        if (index == size) {
            addLast(data);
            return true;
        }
        Node<E> before = getNode(index - 1);
        Node<E> newNode = new Node<>(data);
        newNode.setNext(before.getNext());
        before.setNext(newNode);
        size++;
        return true;
    }

    // ---------- emoving ----------

    // Removes and returns the first element. Same as removeFirst.
    public E remove() {
        return removeFirst();
    }

    // Removes and returns the first element, or null if empty. O(1)
    public E removeFirst() {
        if (isEmpty()) {
            return null;
        }
        E data = head.getData();
        head = head.getNext();
        size--;
        if (isEmpty()) {
            tail = null;
        }
        return data;
    }

    // Removes and returns the last element, or null if empty. O(n)
    public E removeLast() {
        if (isEmpty()) {
            return null;
        }
        if (size == 1) {
            return removeFirst();
        }
        Node<E> beforeTail = getNode(size - 2);
        E data = tail.getData();
        beforeTail.setNext(null);
        tail = beforeTail;
        size--;
        return data;
    }

    // Removes and returns the element at index, or null if out of range. O(n)
    public E removeAt(int index) {
        if (index < 0 || index >= size) {
            return null;
        }
        if (index == 0) {
            return removeFirst();
        }
        Node<E> before = getNode(index - 1);
        Node<E> target = before.getNext();
        before.setNext(target.getNext());
        if (target == tail) {
            tail = before;
        }
        size--;
        return target.getData();
    }

    // Removes the first element equal to data (uses equals()). O(n)
    // Returns true if something was removed.
    public boolean remove(E data) {
        int index = indexOf(data);
        if (index == -1) {
            return false;
        }
        removeAt(index);
        return true;
    }

    // Removes everything. O(1)
    public void clear() {
        head = null;
        tail = null;
        size = 0;
    }



    // Returns the first element without removing it, or null if empty. O(1)
    public E peek() {
        return peekFirst();
    }

    public E peekFirst() {
        if (isEmpty()) {
            return null;
        }
        return head.getData();
    }

    // Returns the last element without removing it, or null if empty. O(1)
    public E peekLast() {
        if (isEmpty()) {
            return null;
        }
        return tail.getData();
    }

    // Returns the element at index, or null if out of range. O(n)
    public E get(int index) {
        if (index < 0 || index >= size) {
            return null;
        }
        return getNode(index).getData();
    }

    // Returns the index of the first element equal to data, or -1. O(n)
    public int indexOf(E data) {
        Node<E> current = head;
        int index = 0;
        while (current != null) {
            E value = current.getData();
            if (value == null ? data == null : value.equals(data)) {
                return index;
            }
            current = current.getNext();
            index++;
        }
        return -1;
    }

    public boolean contains(E data) {
        return indexOf(data) != -1;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }

    // Shows the list like [a, b, c]
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        Node<E> current = head;
        while (current != null) {
            sb.append(current.getData());
            if (current.getNext() != null) {
                sb.append(", ");
            }
            current = current.getNext();
        }
        sb.append("]");
        return sb.toString();
    }

    // helper

    // Walks to the node at index. Caller must check the index first.
    private Node<E> getNode(int index) {
        Node<E> current = head;
        for (int i = 0; i < index; i++) {
            current = current.getNext();
        }
        return current;
    }
}