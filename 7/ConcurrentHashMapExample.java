import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

public class ConcurrentHashMapExample {
    public static void main(String[] args) {
        final ConcurrentHashMap<Integer, String> concurrentMap = new ConcurrentHashMap<>();

        Thread concurrentMapUpdater = new Thread(() -> {
            for (int i = 1; i <= 5; i ++) {
                concurrentMap.put(i, "Value-" + i);
                try {
                    Thread.sleep(50);
                } catch(InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        });

        Thread concurrentMapIterator = new Thread(() -> {
            try {
                Thread.sleep(300);
            } catch(InterruptedException e) {
                Thread.currentThread().interrupt();
            }

            for (Map.Entry<Integer, String> entry: concurrentMap.entrySet()) {
                System.out.println("concurrentMap Iteration - Key: " + entry.getKey() + ", Value: " + entry.getValue());
            }
        });

        concurrentMapUpdater.start();
        concurrentMapIterator.start();
        try {
            concurrentMapUpdater.join();
            concurrentMapIterator.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        System.out.println("Final concurrentMap: " + concurrentMap);
    }
}