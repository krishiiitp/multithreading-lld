import java.util.concurrent.*;

public class CountingSemaphoreExample {
    private static final Semaphore semaphore = new Semaphore(3);

    public static void main(String[] args) {
        for (int i = 1; i <= 5; i ++) {
            final int threadNum = i;
            Thread t = new Thread(() -> accessCriticalSection("Thread-" + threadNum));
            t.start();
        }
    }

    private static void accessCriticalSection(String threadName) {
        try {
            System.out.println(threadName + " is trying to acquire lock!");
            semaphore.acquire();
            System.out.println(threadName + " acquired the lock!");
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            semaphore.release();
            System.out.println(threadName + " released the lock!");
        }
    }
}