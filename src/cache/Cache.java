package cache;

/**
 * Generic interface defining fundamental operations for a key-value cache.
 *
 * @param <K> Key type
 * @param <V> Value type
 */
public interface Cache<K, V> {
    /**
     * Associates the specified value with the specified key in this cache.
     * If the cache reaches maximum capacity, an eviction policy may be applied.
     *
     * @param key   key with which the specified value is to be associated
     * @param value value to be associated with the specified key
     */
    void put(K key, V value);

    /**
     * Returns the value to which the specified key is mapped,
     * or {@code null} if this cache contains no mapping for the key.
     *
     * @param key the key whose associated value is to be returned
     * @return the value to which the specified key is mapped, or {@code null}
     */
    V get(K key);

    /**
     * Returns the number of key-value mappings currently in this cache.
     *
     * @return cache size
     */
    int size();

    /**
     * Returns the configured maximum capacity of this cache.
     *
     * @return maximum capacity
     */
    int capacity();

    /**
     * Returns {@code true} if this cache contains a mapping for the specified key.
     *
     * @param key key whose presence in this cache is to be tested
     * @return {@code true} if mapping exists
     */
    boolean containsKey(K key);

    /**
     * Removes all mappings from this cache.
     */
    void clear();
}
