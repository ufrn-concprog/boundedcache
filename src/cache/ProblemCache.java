package cache;

import java.util.NoSuchElementException;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Problematic implementation demonstrating a classic <em>check-then-act</em>
 * compound action race condition.
 *
 * <p>Even though {@link ConcurrentHashMap} is thread-safe for individual atomic operations,
 * combining non-atomic operations (check size -> evict key -> put new key) without external
 * synchronization allows multiple concurrent threads to interleave and exceed {@code maxCapacity},
 * or cause {@link NoSuchElementException} when attempting eviction on concurrently modified keys.</p>
 *
 * @param <K> Key type
 * @param <V> Value type
 */
public class ProblemCache<K, V> implements Cache<K, V> {
    /** Map of key-value pairs */
    protected final ConcurrentHashMap<K, V> map = new ConcurrentHashMap<>();

    /**  Maximum allowed entries */
    protected final int maxCapacity;

    /**
     * Constructs a {@code ProblemCache} with the given maximum capacity.
     * @param maxCapacity maximum allowed entries
     */
    public ProblemCache(int maxCapacity) {
        if (maxCapacity <= 0) {
            throw new IllegalArgumentException("Capacity must be positive: " + maxCapacity);
        }
        this.maxCapacity = maxCapacity;
    }

    @Override
    public void put(K key, V value) {
        // Check-then-act race condition:
        // Interleaved executions between the size check and eviction/insertion
        // allow the map size to exceed the maximum capacity under concurrent load.
        if (map.size() >= maxCapacity) {
            map.remove(map.keys().nextElement());
        }
        map.put(key, value);
    }

    @Override
    public V get(K key) {
        return map.get(key);
    }

    @Override
    public int size() {
        return map.size();
    }

    @Override
    public int capacity() {
        return maxCapacity;
    }

    @Override
    public boolean containsKey(K key) {
        return map.containsKey(key);
    }

    @Override
    public void clear() {
        map.clear();
    }
}
