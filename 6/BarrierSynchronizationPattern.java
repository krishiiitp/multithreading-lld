import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;

public class BarrierSynchronizationPattern {
    static class SemaphoreBarrier {
        private final int parties;
        private int count;
        private final Semaphore mutex = new Semaphore(1);
        private final Semaphore barrier = new Semaphore(0);

        public SemaphoreBarrier(int parties) {
            this.parties = parties;
            this.count = parties;
        }

        public void await() throws InterruptedException {
            mutex.acquire();
            count --;
            if (count == 0) {
                barrier.release(parties - 1);
                count = parties;
                mutex.release();
            } else {
                mutex.release();
                barrier.acquire();
            }
        }
    }

    public static void main(String[] args) {
        final int numThreads = 5;
        final SemaphoreBarrier barrier = new SemaphoreBarrier(numThreads);

        ExecutorService executor = Executors.newFixedThreadPool(numThreads, new ThreadFactory() {
            private int counter = 1;
            @Override
            public Thread newThread(Runnable r) {
                Thread t = new Thread(r, "Worker-" + counter);
                counter++;
                return t;
            }
        });

        for (int i = 0; i < numThreads; i++) {
            executor.submit(() -> {
                try {
                    System.out.println(Thread.currentThread().getName() + " doing phase 1 work");
                    Thread.sleep((long) (Math.random() * 1000));
                    System.out.println(
                        Thread.currentThread().getName() + " arrived at barrier after phase 1");
                    barrier.await();

                    System.out.println(Thread.currentThread().getName() + " starting phase 2");
                    Thread.sleep((long) (Math.random() * 1000));
                    System.out.println(Thread.currentThread().getName() + " finished phase 2");
                    barrier.await();

                    System.out.println(Thread.currentThread().getName() + " starting phase 3");
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    System.out.println(Thread.currentThread().getName() + " was interrupted");
                }
            });
        }

        executor.shutdown();
        try {
            if (!executor.awaitTermination(30, TimeUnit.SECONDS)) {
                System.out.println("Some tasks did not finish in time");
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            System.out.println("Main thread interrupted");
            executor.shutdownNow();
        }
        System.out.println("All tasks completed");
    }
}