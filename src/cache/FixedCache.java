package cache;

/**
 * Thread-safe implementation of {@link Cache} using synchronized methods.
 *
 * <p>By synchronizing compound actions (size check -> eviction -> insertion), this cache
 * guarantees atomicity, ensuring the cache size never exceeds {@code maxCapacity}
 * and eliminating concurrency errors.</p<
 *
 * @param <K> Key type
 * @param <V> Value type
 */
public class FixedCache<K, V> extends ProblemCache<K, V> {
    /**
     * Constructs a {@code FixedCache} with the given maximum capacity.
     * @param maxCapacity maximum allowed entries
     */
    public FixedCache(int maxCapacity) {
        super(maxCapacity);
    }

    @Override
    public synchronized void put(K key, V value) {
        super.put(key, value);
    }

    @Override
    public synchronized V get(K key) {
        return super.get(key);
    }

    @Override
    public synchronized int size() {
        return super.size();
    }

    @Override
    public synchronized boolean containsKey(K key) {
        return super.containsKey(key);
    }

    @Override
    public synchronized void clear() {
        super.clear();
    }
}
