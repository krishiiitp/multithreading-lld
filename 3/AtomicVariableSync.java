import java.util.concurrent.atomic.AtomicInteger;

class AtomicVariableSync {
    private AtomicInteger counter = new AtomicInteger(0);

    public void increment() {
        counter.incrementAndGet(); // Atomically increments counter
    }

    public int getCounter() {
        return counter.get();
    }

    public static void main(String[] args) {
        final AtomicVariableSync example = new AtomicVariableSync();

        int numberOfThreads = 10;
        int incrementsPerThread = 100;

        Thread[] threads = new Thread[numberOfThreads];

        for (int i = 0; i < numberOfThreads; i++) {
            int threadId = i + 1;

            threads[i] = new Thread(() -> {
                for (int j = 0; j < incrementsPerThread; j++) {
                    example.increment();
                }
            }, "Thread-" + threadId);

            threads[i].start();
        }

        for (int i = 0; i < numberOfThreads; i++) {
            try {
                threads[i].join();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

        System.out.println("Final Counter Value: " + example.getCounter());
    }
}