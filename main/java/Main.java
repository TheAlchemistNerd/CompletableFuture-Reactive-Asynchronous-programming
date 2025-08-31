public class Main {
    public static void main(String[] args) {

        /*
        ProductService service = new ProductService();
        String productId = "PROD123";

        service.fetchProductDetails(productId)
                .thenAccept(product -> System.out.println("Result: " + product))
                .exceptionally(throwable -> {
                    System.out.println("Error: " + throwable.getMessage());
                    return null;
                });

        // Allow sometime for async execution
        try {
            Thread.sleep(6000); // wait for 6 seconds
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        service.shutdown(); // Clean up resources
        */

        ReactiveProductService reactiveService = new ReactiveProductService();
        reactiveService.fetchProductDetailsReactively("PROD123")
                .subscribe(product -> System.out.println("Reactive Result: " + product));

        try {
            Thread.sleep(6000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        reactiveService.shutdown();
    }
}