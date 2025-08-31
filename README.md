# Asynchronous Programming with CompletableFuture and Project Reactor

This project demonstrates asynchronous programming in Java using `CompletableFuture` and Project Reactor to fetch data from multiple sources concurrently. It serves as an educational example of how to write non-blocking, resilient code that can mitigate risks such as deadlocks and system overload.

## Key Concepts Illustrated

This project showcases several important concepts in modern concurrent programming:

1.  **Asynchronous Execution**: Using `CompletableFuture` to perform long-running operations (like network calls) without blocking the main thread.
2.  **Concurrent Operations**: Fetching product price and stock from two different (simulated) APIs at the same time.
3.  **Combining Results**: Aggregating the results from multiple asynchronous operations into a single data object (`Product`).
4.  **Resilience and Fault Tolerance**:
    *   **Timeouts**: Using `.orTimeout()` to prevent threads from waiting indefinitely for a response.
    *   **Error Handling**: Using `.exceptionally()` to provide fallback values when an API call fails, ensuring the application can continue to function.
5.  **Thread Management**: Using a fixed-size `ExecutorService` to control the number of threads and prevent resource exhaustion.
6.  **Reactive Programming**: Demonstrating an alternative approach using Project Reactor (`Mono`) to compose asynchronous operations in a more declarative style.
7.  **Bridging `CompletableFuture` and Reactive Streams**: Converting a `CompletableFuture` to a `Mono` to integrate legacy or non-reactive code into a reactive pipeline.

## How it Works

The application consists of three main classes:

*   `ProductService.java`: This is the core service that uses `CompletableFuture` to fetch product details.
    *   It simulates two API clients (`priceApi` and `stockApi`) that have random delays and a chance of failure.
    *   The `fetchProductDetails` method creates two `CompletableFuture`s, one for fetching the price and one for the stock.
    *   `CompletableFuture.allOf` is used to wait for both futures to complete.
    *   `.thenApplyAsync` is used to combine the results into a `Product` object once they are all available.
    *   Timeouts and fallback values are implemented for resilience.

*   `ReactiveProductService.java`: This service extends `ProductService` and wraps the `CompletableFuture`-based method in a reactive stream using Project Reactor.
    *   The `fetchProductDetailsReactively` method converts the `CompletableFuture<Product>` into a `Mono<Product>`.
    *   It uses a `Scheduler` to ensure the operation runs on a non-blocking thread pool.
    *   Error handling and success logging are done declaratively using `doOnError`, `doOnSuccess`, and `onErrorResume`.

*   `Main.java`: The entry point of the application. It demonstrates how to call both the `ProductService` and the `ReactiveProductService`. The `Thread.sleep()` is used to keep the JVM alive to allow the asynchronous operations to complete.

## How to Run the Project

1.  **Compile the code**:
    ```bash
    javac main/java/*.java
    ```
2.  **Run the application**:
    ```bash
    java main.java.Main
    ```

You can switch between the `CompletableFuture` and the reactive implementation by commenting/uncommenting the relevant sections in `Main.java`.

## A Note on `.join()` and `.block()`: Demonstration vs. Real-World Applications

In the `Main.java` class, we use `.join()` and `.block()` to wait for the asynchronous operations to complete. This is a deliberate choice to make the example runnable as a simple command-line application. If we didn't block the main thread, the JVM would exit before the asynchronous tasks could finish, and we wouldn't see the output.

However, **this is not how you would write code in a real-world, high-throughput application** (like a web service).

In a production environment, blocking the main request thread would defeat the purpose of asynchronous programming. The goal is to free up the request thread to handle other incoming requests while the long-running task executes on a separate thread pool.

### Real-World Example (e.g., in a Spring Boot WebFlux Controller)

In a reactive web framework, you would return the `Mono` or `CompletableFuture` directly. The framework would then handle the subscription and response writing under the hood, without blocking.

```java
// In a Spring Boot Controller
@GetMapping("/product/{id}")
public Mono<Product> getProductDetails(@PathVariable String id) {
    // The method returns immediately with a Mono.
    // The framework subscribes to it and sends the HTTP response when the data is ready.
    // The request thread is not blocked.
    return reactiveProductService.fetchProductDetailsReactively(id);
}
```

In summary, the use of `.join()` and `.block()` in this project is a practical necessity for demonstration. In a real application, you would embrace the fully non-blocking model by propagating the asynchronous types (`CompletableFuture`, `Mono`) up the call stack.

## Mitigating Deadlock Risk

While this example doesn't create a classic deadlock scenario (two threads waiting for each other), it addresses related concurrency issues that can lead to system instability:

*   **Thread Starvation**: By using a fixed-size thread pool, we limit the number of concurrent operations, preventing the application from creating an unbounded number of threads and running out of memory or CPU resources.
*   **Indefinite Waiting**: The use of `.orTimeout()` ensures that a thread will not wait forever for a response from a slow or unresponsive service. This is crucial in distributed systems where network issues are common.
*   **Resource Management**: The `shutdown()` method ensures that the `ExecutorService` is properly terminated, releasing its resources.

By implementing these patterns, the application becomes more robust and less likely to suffer from the kind of resource contention and indefinite blocking that can lead to deadlocks or system failure.
