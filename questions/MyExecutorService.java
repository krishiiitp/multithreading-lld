import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class MyExecutorService {
    private final int nThreads;
    private final WorkerThread[] workers;
    private final BlockingQueue<Runnable> taskQueue;

    public MyExecutorService(int nThreads) {
        this.nThreads = nThreads;
        taskQueue = new LinkedBlockingQueue<>();
        workers = new WorkerThread[nThreads];

        // Start worker threads
        for (int i = 0; i < nThreads; i++) {
            workers[i] = new WorkerThread(taskQueue);
            workers[i].start();
        }
    }

    public void submit(Runnable task) {
        try {
            taskQueue.put(task); // enqueue the task
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    // Optional: shutdown implementation
    public void shutdown() {
        for (int i = 0; i < nThreads; i++) {
            submit(() -> {
                throw new ShutdownSignal();
            });
        }
    }

    // Worker thread class
    private static class WorkerThread extends Thread {
        private final BlockingQueue<Runnable> taskQueue;

        WorkerThread(BlockingQueue<Runnable> taskQueue) {
            this.taskQueue = taskQueue;
        }

        @Override
        public void run() {
            try {
                while (true) {
                    Runnable task = taskQueue.take(); // blocks until task available
                    try {
                        task.run();
                    } catch (ShutdownSignal e) {
                        break; // exit thread
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    // Custom exception to signal shutdown
    private static class ShutdownSignal extends RuntimeException {}
    
    // Test main
    public static void main(String[] args) {
        MyExecutorService executor = new MyExecutorService(3);

        for (int i = 1; i <= 10; i++) {
            final int taskId = i;
            executor.submit(() -> {
                System.out.println(Thread.currentThread().getName() + " running task " + taskId);
                try { Thread.sleep(500); } catch (InterruptedException e) {}
            });
        }

        executor.shutdown();
    }
}
