class SharedResource {
    synchronized void waitExample() {
        System.out.println(Thread.currentThread().getName() + " is waiting...");
        try {
            wait();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        System.out.println(Thread.currentThread().getName() + " resumed after notify");
    }

    synchronized void notifyExample() {
        System.out.println("Notifying a waiting thread...");
        notify();
    }
}

class SleepAndWait {
    public static void main(String[] args) {
        SharedResource shared = new SharedResource();

        Thread t1 = new Thread(() -> shared.waitExample(), "Thread-1");
        Thread t2 = new Thread(() -> {
            try {
                Thread.sleep(2000);
                shared.notifyExample();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }, "Thread-2");

        t1.start();
        t2.start();
    }
}