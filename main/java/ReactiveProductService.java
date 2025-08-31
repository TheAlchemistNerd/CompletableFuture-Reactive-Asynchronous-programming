import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.concurrent.ExecutorService;
import java.util.logging.Level;

public class ReactiveProductService extends ProductService {

    public ReactiveProductService(ExecutorService executorService) {
        super(executorService);
    }

    public Mono<Product> fetchProductDetailsReactively(String productId) {
        return Mono.fromFuture(fetchProductDetails(productId))
                .subscribeOn(Schedulers.boundedElastic()) // Non-blocking schedular
                .doOnError(throwable -> LOGGER.log(Level.WARNING, "Reactive fetch failed", throwable))
                .doOnSuccess(product -> LOGGER.info("Reactive fetch succeeded: " + product))
                .onErrorResume(e -> Mono.just(new Product(productId))); // Fallback
    }
}
