import java.util.concurrent.CopyOnWriteArrayList;

public class CopyOnWriteArrayListExample {
    public static void main(String[] args) {
        final CopyOnWriteArrayList<Integer> cowList = new CopyOnWriteArrayList<>();

        cowList.add(1);
        cowList.add(2);
        cowList.add(3);

        Thread cowListWriter = new Thread(() -> {
            try {
                Thread.sleep(50);
                for (int i = 4; i <= 6; i ++) {
                    System.out.println("CopyOnWriteArrayListExample Writer adding: " + i);
                    cowList.add(i);
                    Thread.sleep(50);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        Thread cowListReader = new Thread(() -> {
            try {
                Thread.sleep(25);
                for (Integer i: cowList) {
                    System.out.println("CopyOnWriteArrayListExample Reader read: " + i);
                    Thread.sleep(50);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        cowListWriter.start();
        cowListReader.start();

        try {
            cowListWriter.join();
            cowListReader.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        System.out.println("Final cowList: " + cowList);
    }
}