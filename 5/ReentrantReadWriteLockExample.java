import java.util.concurrent.*;
import java.util.concurrent.locks.*;

public class ReentrantReadWriteLockExample {
    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();
    private int logvalue = 0;

    private void simulatework() {
        long sum = 0;
        for (int i = 0; i < 500000; i ++) {
            sum += i;
        }
    }

    public void writeValue(String taskName, int newValue) {
        lock.writeLock().lock();
        try {
            System.out.println(taskName + " (write): Acquired Write Lock");
            simulatework();
            logvalue = newValue;
            System.out.println(taskName + " (write): Update logvalue to: " + logvalue);
        } finally {
            System.out.println(taskName + " (write): Released Write Lock");
            lock.writeLock().unlock();
        } 
    }

    public void readValue(String taskName) {
        lock.readLock().lock();
        try {
            System.out.println(taskName + " (read): Acquired Read Lock");
            simulatework();
            System.out.println(taskName + " (read): Finished Reading!");
        } finally {
            System.out.println(taskName + " (read): Released Read Lock");
            lock.readLock().unlock();
        }
    }

    public static void main(String[] args) {
        ReentrantReadWriteLockExample example = new ReentrantReadWriteLockExample();

        ExecutorService executorService = Executors.newFixedThreadPool(4);

        executorService.submit(() -> example.readValue("Reader-1"));
        executorService.submit(() -> example.readValue("Reader-2"));
        executorService.submit(() -> example.readValue("Reader-3"));

        executorService.submit(() -> example.writeValue("Writer-1", 100));

        executorService.submit(() -> example.readValue("Reader-4"));
        executorService.submit(() -> example.readValue("Reader-2"));

        executorService.submit(() -> example.writeValue("Writer-2", 200));

        executorService.shutdown();
        try {
            if (executorService.awaitTermination(5, TimeUnit.SECONDS)) {
                System.out.println("Completed!");
            } else {
                System.out.println("Timeout: Not All Tasks Finished!");
            }
        } catch (InterruptedException e) {
            System.err.println("Interrupted while waiting for Tasks to Finish!");
            Thread.currentThread().interrupt();
        }
    }
}