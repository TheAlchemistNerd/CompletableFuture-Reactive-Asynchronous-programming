import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Main {
    public static void main(String[] args) {
        String productId = "PROD123";

        // Use try-with-resources to manage the ExecutorService lifecycle
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            // --- CompletableFuture Example ---
            System.out.println("--- Running CompletableFuture Example with Virtual Threads ---");
            ProductService service = new ProductService(executor);
            service.fetchProductDetails(productId)
                    .thenAccept(product -> System.out.println("CompletableFuture Result: " + product))
                    .exceptionally(throwable -> {
                        System.out.println("CompletableFuture Error: " + throwable.getMessage());
                        return null;
                    }).join(); // Block here for the example to complete before moving on

            System.out.println(); // Spacer

            // --- Reactive Example ---
            System.out.println("--- Running Reactive Example ---");
            ReactiveProductService reactiveService = new ReactiveProductService(executor);
            reactiveService.fetchProductDetailsReactively(productId)
                    .doOnSuccess(product -> System.out.println("Reactive Result: " + product))
                    .block(); // Block here for the example to complete

        } // Executor is automatically shut down here

        System.out.println("\nExecutor service shut down. Application finished.");
    }
}
