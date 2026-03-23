public class SnapshotMap<K, V> {
    private final ConcurrentHashMap<K, V> map = new ConcurrentHashMap<>();
    private final Map<Integer, Map<K, V> > snapshots = new ConcurrentHashMap<>();
    private final AtomicInteger snapshotVersion = new AtomicInteger(0);

    public void put(K key, V value) {
        map.put(key, value);
    }

    public V get(K key) {
        return map.get(key);
    }

    public synchronized int takeSnapshot() {
        int currentSnapshot = snapshotVersion.getAndIncrement();
        snapshots.put(currentSnapshot, new HashMap<>(map));
        return currentSnapshot;
    }

    public V getFromSnapshot(K key, int snapshotId) {
        Map<K, V> snapshot = snapshots.get(snapshotId);
        return snapshot != null ? snapshot.get(key) : null;
    }
}