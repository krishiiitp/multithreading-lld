import java.util.concurrent.*;

public class CompletableFutureExample {
    public static void main(String[] args) {
        ExecutorService executor = Executors.newFixedThreadPool(4);

        CompletableFuture<User> userFuture = CompletableFuture.supplyAsync(() -> fetchUser(), executor);

        CompletableFuture<Integer> userIdFuture = userFuture.thenApply(user -> {
            System.out.println("thenApply running on: " + Thread.currentThread().getName());
            return user.id;
        });

        CompletableFuture<Order> orderFuture = userIdFuture.thenCompose(
            id -> CompletableFuture.supplyAsync(() -> fetchOrder(id), executor)
        );

        CompletableFuture<Double> priceFuture = CompletableFuture.supplyAsync(() -> fetchPrice(), executor);
        CompletableFuture<Double> discountFuture = CompletableFuture.supplyAsync(() -> fetchDiscount(), executor);

        CompletableFuture<Double> finalAmountFuture = priceFuture.thenCombine(discountFuture, (price, discount) -> (price - (price * discount)));

        CompletableFuture<Bill> billFuture = orderFuture.thenCombine(finalAmountFuture, (order, amount) -> new Bill(order.orderId, amount));

        billFuture.thenAccept(bill -> {
            System.out.println("Final Bill: " + bill.toString());
            System.out.println("thenAccept executed by: " + Thread.currentThread().getName());
        });
        billFuture.join();

        executor.shutdown();
    }

    static User fetchUser() {
        sleep(300);
        System.out.println("Fetching user...");
        return new User(101, "Krish");
    }

    static Order fetchOrder(int userId) {
        sleep(500);
        System.out.println("Fetching order for user: " + userId);
        return new Order(999);
    }

    static double fetchPrice() {
        sleep(500);
        System.out.println("Fetching price...");
        return 1000.0;
    }

    static double fetchDiscount() {
        sleep(350);
        System.out.println("Fetching discount...");
        return 0.10; // 10%
    }

    static void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (Exception e) {

        }
    }
}

class User {
    int id;
    String name;

    User(int id, String name) {
        this.id = id;
        this.name = name;
    }
}

class Order {
    int orderId;
    Order(int orderId) {
        this.orderId = orderId;
    }
}

class Bill {
    int orderId;
    double amount;
    Bill(int orderId, double amount) {
        this.orderId = orderId;
        this.amount = amount;
    }

    public String toString() {
        return "OrderID: " + orderId + " Payable Amount: " + amount;
    }
}

