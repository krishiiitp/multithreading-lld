import java.util.concurrent.*;
import java.util.concurrent.locks.*;

public class TryLockExample {
    private final ReentrantLock lock = new ReentrantLock();

    public void longTask(String taskName) {
        lock.lock();
        try {
            System.out.println(taskName + " acquired lock & is performing a long task!");
            Thread.sleep(5000);
            System.out.println(taskName + " finished the task & is releasing the lock!");
        } catch (InterruptedException e) {
            System.out.println(taskName + " was Interrupted!");
            Thread.currentThread().interrupt();
        } finally {
            lock.unlock();
        }
    }

    public void tryLockTask(String taskName) {
        try {
            // tried to acquire lock for 2s
            if (lock.tryLock(2, TimeUnit.SECONDS)) {
                try {
                    System.out.println(taskName + " acquired lock using tryLock() & its performing its task!");
                } finally {
                    lock.unlock();
                }
            } else {
                System.out.println(taskName + " couldn't acquire lock after trying for 2s");
            }

        } catch (InterruptedException e) {
            System.out.println(taskName + " was Interrupted waiting for the lock!");
            Thread.currentThread().interrupt();
        }
    }

    public static void main(String[] args) {
        TryLockExample example = new TryLockExample();
        ExecutorService executorService = Executors.newFixedThreadPool(2);

        executorService.submit(() -> example.longTask("Task-A"));

        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        executorService.submit(() -> example.tryLockTask("Task-B"));

        executorService.shutdown();
    }
}