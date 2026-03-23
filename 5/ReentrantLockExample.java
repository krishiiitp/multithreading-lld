import java.util.concurrent.*;
import java.util.concurrent.locks.*;

public class ReentrantLockExample {
    private int counter = 0;

    private final ReentrantLock lock = new ReentrantLock();

    public void increment() {
        lock.lock();
        try {
            System.out.println(Thread.currentThread().getName() + " acquired the lock.");
            counter ++;
            System.out.println(Thread.currentThread().getName() + " incremented the counter to: " + counter);
        } finally {
            System.out.println(Thread.currentThread().getName() + " released the lock.");
            lock.unlock();
        }
    }

    public int getCounter() {
        return counter;
    }

    public static void main(String[] args) {
        ReentrantLockExample example = new ReentrantLockExample();

        ExecutorService executorService = Executors.newFixedThreadPool(5);

        for (int i = 0; i < 5; i ++) {
            executorService.submit(() -> {
                example.increment();
            });
        }

        executorService.shutdown();
        try {
            if (executorService.awaitTermination(5, TimeUnit.SECONDS)) {
                System.out.println("Final Counter Value: " + example.getCounter());
            } else {
                System.out.println("Timeout: Not All Tasks Finished!");
            }
        } catch (InterruptedException e) {
            System.err.println("Interrupted while waiting for Tasks to Finish!");
            Thread.currentThread().interrupt();
        }
    }
}