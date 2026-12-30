package airport;

/**
 * Each bucket holds a custom linked list. Use stable keys such as String.
 * Null keys and values are rejected, so a null lookup always means missing.
 */
public class MyHashMap<K, V> {
    private static final class Entry<K, V> {
        final K key;
        V value;

        Entry(K key, V value) {
            this.key = key;
            this.value = value;
        }

        // MyLinkedList.indexOf uses equals. Only the key identifies an entry.
        @Override public boolean equals(Object other) {
            return other instanceof Entry<?, ?> entry && key.equals(entry.key);
        }

        @Override public int hashCode() {
            return key.hashCode();
        }
    }

    private MyLinkedList<Entry<K, V>>[] buckets = newTable(8);
    private int size;

    @SuppressWarnings("unchecked")
    private MyLinkedList<Entry<K, V>>[] newTable(int capacity) {
        // Java cannot create an array of a parameterized generic type directly.
        return (MyLinkedList<Entry<K, V>>[]) new MyLinkedList<?>[capacity];
    }

    private int bucket(K key) {
        if (key == null) throw new IllegalArgumentException("Missing key");
        return Math.floorMod(key.hashCode(), buckets.length);
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public void clear() {
        buckets = newTable(8);
        size = 0;
    }

    public V get(K key) {
        MyLinkedList<Entry<K, V>> chain = buckets[bucket(key)];
        if (chain == null) return null;
        int i = chain.indexOf(new Entry<>(key, null));
        return i < 0 ? null : chain.get(i).value;
    }

    public boolean containsKey(K key) {
        return get(key) != null;
    }

    // Return the old value on an update, or null for a new key.
    public V put(K key, V value) {
        if (value == null) throw new IllegalArgumentException("Missing value");
        int b = bucket(key);
        if (buckets[b] == null) buckets[b] = new MyLinkedList<>();
        MyLinkedList<Entry<K, V>> chain = buckets[b];
        Entry<K, V> item = new Entry<>(key, value);
        int i = chain.indexOf(item);
        if (i >= 0) {
            Entry<K, V> old = chain.get(i);
            V previous = old.value;
            old.value = value;
            return previous;
        }
        chain.addLast(item);
        size++;
        if (size > buckets.length * 3 / 4) grow();
        return null;
    }

    public V remove(K key) {
        MyLinkedList<Entry<K, V>> chain = buckets[bucket(key)];
        if (chain == null) return null;
        int i = chain.indexOf(new Entry<>(key, null));
        if (i < 0) return null;
        size--;
        return chain.removeAt(i).value;
    }

    /** A list for filtering by name or status. The order follows the buckets. */
    public MyLinkedList<V> values() {
        MyLinkedList<V> result = new MyLinkedList<>();
        for (MyLinkedList<Entry<K, V>> chain : buckets) {
            if (chain == null) continue;
            for (int i = 0; i < chain.size(); i++) result.addLast(chain.get(i).value);
        }
        return result;
    }

    private void grow() {
        // A different table length changes the bucket numbers for existing keys.
        MyLinkedList<Entry<K, V>>[] old = buckets;
        buckets = newTable(old.length * 2);
        for (MyLinkedList<Entry<K, V>> chain : old) {
            if (chain == null) continue;
            while (!chain.isEmpty()) {
                Entry<K, V> item = chain.removeFirst();
                int b = bucket(item.key);
                if (buckets[b] == null) buckets[b] = new MyLinkedList<>();
                buckets[b].addLast(item);
            }
        }
    }
}
