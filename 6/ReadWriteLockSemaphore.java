import java.util.concurrent.*;

public class ReadWriteLockSemaphore {
    private int readCount = 0;
    private final Semaphore mutex = new Semaphore(1);
    private final Semaphore wrt = new Semaphore(1);

    public void lockRead() throws InterruptedException {
        mutex.acquire();
        readCount ++;

        if (readCount == 1) {
            wrt.acquire();
        }

        mutex.release();
    }

    public void unlockRead() throws InterruptedException {
        mutex.acquire();
        readCount --;
        if (readCount == 0) {
            wrt.release();
        }
        mutex.release();
    }

    public void lockWrite() throws InterruptedException {
        wrt.acquire();
    }

    public void unlockWrite() throws InterruptedException {
        wrt.release();
    }

    public static void main(String[] args) {
        ReadWriteLockSemaphore example = new ReadWriteLockSemaphore();

        Runnable readerTask = () -> {
            try {
                example.lockRead();
                System.out.println(Thread.currentThread().getName() + " is reading.");
                Thread.sleep(500);
                System.out.println(Thread.currentThread().getName() + " finished reading.");
                example.unlockRead();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        };

        Runnable writerTask = () -> {
            try {
                example.lockWrite();
                System.out.println(Thread.currentThread().getName() + " is writing.");
                Thread.sleep(500);
                System.out.println(Thread.currentThread().getName() + " finished writing.");
                example.unlockWrite();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        };

        Thread reader1 = new Thread(readerTask, "Reader-1");
        Thread reader2 = new Thread(readerTask, "Reader-2");
        Thread writer1 = new Thread(writerTask, "Writer-1");
        writer1.start();
        reader1.start();
        reader2.start();
    }
}