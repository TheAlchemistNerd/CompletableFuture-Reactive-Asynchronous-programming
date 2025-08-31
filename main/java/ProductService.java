import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ProductService {
    static final Logger LOGGER = Logger.getLogger(ProductService.class.getName());
    private static final long TIMEOUT_SECONDS = 5; // Timeout per API call
    private static final ExecutorService EXECUTOR_SERVICE =
            Executors.newFixedThreadPool(10);  // Thread pool for async tasks

    // Simulated API client
    private final Map<String, ProductApiClient> apiClients;

    public ProductService() {
        this.apiClients = new HashMap<>();
        apiClients.put("priceApi", new ProductApiClient("priceApi"));
        apiClients.put("stockApi", new ProductApiClient("stockApi"));
    }

    // Product data structure
    public static class Product {
        private final String productId;
        private Double price;
        private Integer stock;

        public Product(String productId) {
            this.productId = productId;
        }

        public void setPrice(Double price) {
            this.price = price;
        }

        public void setStock(Integer stock) {
            this.stock = stock;
        }

        @Override
        public String toString() {
            return "Product{productId=" + productId +
                    ", price=" + price +
                    ", stock=" + stock + "}";
        }
    }

    // Simulated API client (mocked with random delays & failures)
    private static class ProductApiClient {
        private final String apiName;
        private final Random random = new Random();

        public ProductApiClient(String apiName) {
            this.apiName = apiName;
        }

        public CompletableFuture<Double> fetchPrice(String productId) {
            return CompletableFuture.supplyAsync(() -> {
                simulateNetworkDelay();
                if (random.nextDouble() < 0.2) { // 20% chance failure
                    throw new RuntimeException(apiName + " API failure for " + productId);
                }
                return 100.0 + random.nextDouble() * 50; // Mock price
            }, EXECUTOR_SERVICE);
        }

        public CompletableFuture<Integer> fetchStock(String productId) {
            return CompletableFuture.supplyAsync(() -> {
                simulateNetworkDelay();
                if (random.nextDouble() < 0.2) { // 20% chance failure
                    throw new RuntimeException(apiName + " API failure for " + productId);
                }
                return random.nextInt(100); // Mock stock
            }, EXECUTOR_SERVICE);
        }

        private void simulateNetworkDelay() {
            try {
                Thread.sleep(random.nextInt(3000));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException("Interrupted", e);
            }
        }
    }

    public CompletableFuture<Product> fetchProductDetails(String productId) {
        Product product = new Product(productId);

        // Create CompletableFutures for each API call
        CompletableFuture<Double> priceFuture = apiClients.get("priceApi")
                .fetchPrice(productId)
                .orTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .exceptionally(throwable -> {
                    LOGGER.log(Level.WARNING, "Price API failed for " + productId, throwable);
                    return 0.0; // Fallback price
                });

        CompletableFuture<Integer> stockFuture = apiClients.get("stockApi")
                .fetchStock(productId)
                .orTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .exceptionally(throwable -> {
                    LOGGER.log(Level.WARNING, "Stock API failed for " + productId, throwable);
                    return 0; // Fallback stock
                });

        // Combine results when all futures complete
        return CompletableFuture.allOf(priceFuture, stockFuture)
                .thenApplyAsync(v -> {
                    product.setPrice(priceFuture.join());
                    product.setStock(stockFuture.join());
                    return product;
                }, EXECUTOR_SERVICE)
                .whenComplete((result, throwable) -> {
                    if (throwable != null) {
                        LOGGER.log(Level.SEVERE, "Failed to fetch product details failed for " + productId, throwable);
                    } else {
                        LOGGER.info("Successfully fetched product " + result);
                    }
                });
    }

    // Shutdown hook to clean up resources
    public void shutdown() {
        EXECUTOR_SERVICE.shutdown();
        try {
            if (!EXECUTOR_SERVICE.awaitTermination(5, TimeUnit.SECONDS)) {
                EXECUTOR_SERVICE.shutdownNow();
            }
        } catch (InterruptedException e) {
            EXECUTOR_SERVICE.shutdownNow();
            Thread.currentThread().interrupt();
            LOGGER.log(Level.SEVERE, "Executor shutdown interrupted", e);
        }
    }
}
