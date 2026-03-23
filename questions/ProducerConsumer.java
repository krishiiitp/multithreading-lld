public class ProducerConsumer {
    private Queue<Integer> buffer = new LinkedList();
    private int CAPACITY = 5;

    public void producer() throws InterruptedException {
        int value = 0;
        while (true) {
            synchronized(this) {
                if (buffer.size() == CAPACITY) {
                    wait();
                }

                buffer.offer(value ++);
                notifyAll();
            }

            Thread.sleep(1000);
        }
    }

    public void consume() throws InterruptedException {
        while (true) {
            synchronized(this) {
                if (buffer.size() == 0) {
                    wait();
                }

                int result = buffer.poll();
                notifyAll();
            }

            Thread.sleep(1000);
        }
    }

    public static void main(String[] args) {
        ProducerConsumer pc = new ProducerConsumer();

        Thread producer = new Thread(new Runnable() {
            public void run() {
                try {
                    pc.produce();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }, "Producer-Thread");

        Thread consumer = new Thread(new Runnable() {
            public void run() {
                try {
                    pc.consume();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }, "Consumer-Thread");
    }
}