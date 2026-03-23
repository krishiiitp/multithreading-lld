public class ThreadCommunication {
    private final Object lock = new Object();

    private boolean flag = false;

    public void doWait() {
        synchronized(lock) {
            while (!flag) {
                try {
                    System.out.println(Thread.currentThread().getName() + " is waiting.");
                    lock.wait();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    System.out.println(Thread.currentThread().getName() + " was interrupted.");
                }
            }
            System.out.println(Thread.currentThread().getName() + " resumed execution.");
        }
    }

    public void doNotify() {
        synchronized(lock) {
            flag = true;
            System.out.println(Thread.currentThread().getName() + " called notify().");
            lock.notify();
        }
    }

    public void doNotifyAll() {
        synchronized(lock) {
            flag = true;
            System.out.println(Thread.currentThread().getName() + " called notifyAll().");
            lock.notifyAll();
        }
    }

    public static void main(String[] args) {
        System.out.println("Demonstrating notfifyAll()");
        ThreadCommunication demoAll = new ThreadCommunication();
        Thread waiter1 = new Thread(() -> demoAll.doWait(), "Waiter-1");
        Thread waiter2 = new Thread(() -> demoAll.doWait(), "Waiter-2");
        Thread waiter3 = new Thread(() -> demoAll.doWait(), "Waiter-3");

        waiter1.start();
        waiter2.start();
        waiter3.start();

        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        Thread notifyAll = new Thread(() -> demoAll.doNotifyAll(), "Notifier-All");
        notifyAll.start();

        try {
            waiter1.join();
            waiter1.join();
            waiter1.join();
            notifyAll.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}