This Repo is to Demonstrate how the Down stream API calls can be made async using @Async Annotation.

- This Repo also have implementation for FeignClients.
- Below Configuration Enable the Async Capability

* **threadPoolTaskExecutor** configuration

```java
@Configuration
@EnableAsync
public class SpringAsyncConfig {

    @Bean(name = "threadPoolTaskExecutor")
    public Executor threadPoolTaskExecutor() {
        ThreadPoolTaskExecutor threadPoolTaskExecutor = new ThreadPoolTaskExecutor();

        ThreadFactory virtualThreadFactory = Thread.ofVirtual().factory();
        threadPoolTaskExecutor.setThreadFactory(virtualThreadFactory);

        threadPoolTaskExecutor.setCorePoolSize(5); // Minimum number of threads in the pool
        threadPoolTaskExecutor.setMaxPoolSize(300); // Maximum number of threads in the pool
        threadPoolTaskExecutor.setQueueCapacity(500); // Capacity of the queue for holding submitted tasks
        threadPoolTaskExecutor.setThreadNamePrefix("MyAsyncTask-"); // Prefix for the names of threads in the pool
        threadPoolTaskExecutor.setRejectedExecutionHandler(new java.util.concurrent.ThreadPoolExecutor.CallerRunsPolicy()); // Example: use CallerRunsPolicy
        threadPoolTaskExecutor.initialize(); // Initializes the executor
         return threadPoolTaskExecutor;
    }
}

```

* **FeignClient** configuration with `@Async("threadPoolTaskExecutor")`

```java
@FeignClient(name = "order-fulfilment-service-client", url = "http://localhost:8080")
public interface OrderFulfilmentService {

    @Async("threadPoolTaskExecutor")
    @PostMapping(value = "/order-fulfilment-service", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    CompletableFuture<OrderRequest> orderFulfilmentService(OrderRequest orderRequest);


}
```

```bash
curl --location 'http://localhost:8080/order' \
--header 'Content-Type: application/json' \
--data '{
"orderId":"76888766578",
"itemName":"ABC",
"quantity":"10",
"price":"20"
}
'
```

### with ThreadPoolTaskExecutor bean created

#### logs

```
2025-07-29 14:05:28,558 INFO  [orderId:76888766578] [http-nio-8080-exec-2] c.s.a.l.a.LoggingAspect:   logBefore processOrder 
2025-07-29 14:05:28,559 INFO  [orderId:76888766578] [http-nio-8080-exec-2] c.s.a.l.a.LoggingAspect:   logBefore validateInventory 
2025-07-29 14:05:29,566 INFO  [orderId:76888766578] [http-nio-8080-exec-2] c.s.a.l.a.LoggingAspect:  logAfterReturning validateInventory 
2025-07-29 14:05:29,567 INFO  [orderId:76888766578] [http-nio-8080-exec-2] c.s.a.l.a.LoggingAspect:   logBefore processPayment 
2025-07-29 14:05:30,573 INFO  [orderId:76888766578] [http-nio-8080-exec-2] c.s.a.l.a.LoggingAspect:  logAfterReturning processPayment 
2025-07-29 14:05:30,575 INFO  [orderId:76888766578] [http-nio-8080-exec-2] c.s.a.l.a.LoggingAspect:  logAfterReturning processOrder 
```

#### Async Steps Logs

```
2025-07-29 14:05:30,584 INFO  [orderId:] [MyAsyncTask-1] c.s.a.l.a.LoggingAspect:   logBefore sendNotification 
2025-07-29 14:05:30,586 INFO  [orderId:] [MyAsyncTask-2] c.s.a.l.a.LoggingAspect:   logBefore orderFulfilmentService 
2025-07-29 14:05:32,591 INFO  [orderId:] [MyAsyncTask-1] c.s.a.l.a.LoggingAspect:  logAfterReturning sendNotification 
2025-07-29 14:05:32,592 INFO  [orderId:] [MyAsyncTask-2] c.s.a.l.a.LoggingAspect:  logAfterReturning orderFulfilmentService 

```

### without ThreadPoolTaskExecutor bean created

#### logs

```
2025-07-30 09:24:37,006 INFO  [orderId:76888766578] [http-nio-8080-exec-1] c.s.a.l.a.LoggingAspect:   logBefore processOrder 
2025-07-30 09:24:37,006 INFO  [orderId:76888766578] [http-nio-8080-exec-1] c.s.a.l.a.LoggingAspect:   logBefore validateInventory 
2025-07-30 09:24:38,012 INFO  [orderId:76888766578] [http-nio-8080-exec-1] c.s.a.l.a.LoggingAspect:  logAfterReturning validateInventory 
2025-07-30 09:24:38,013 INFO  [orderId:76888766578] [http-nio-8080-exec-1] c.s.a.l.a.LoggingAspect:  validateInventory  executed in 1006 ns 
2025-07-30 09:24:38,013 INFO  [orderId:76888766578] [http-nio-8080-exec-1] c.s.a.l.a.LoggingAspect:   logBefore processPayment 
2025-07-30 09:24:39,019 INFO  [orderId:76888766578] [http-nio-8080-exec-1] c.s.a.l.a.LoggingAspect:  logAfterReturning processPayment 
2025-07-30 09:24:39,019 INFO  [orderId:76888766578] [http-nio-8080-exec-1] c.s.a.l.a.LoggingAspect:  processPayment  executed in 1006 ns 
2025-07-30 09:24:39,020 INFO  [orderId:76888766578] [http-nio-8080-exec-1] c.s.a.l.a.LoggingAspect:  logAfterReturning processOrder 
2025-07-30 09:24:39,020 INFO  [orderId:76888766578] [http-nio-8080-exec-1] c.s.a.l.a.LoggingAspect:  processOrder  executed in 2014 ns 
```

#### Async Steps Logs

```
2025-07-30 09:24:39,023 INFO  [orderId:] [task-1] c.s.a.l.a.LoggingAspect:   logBefore sendNotification 
2025-07-30 09:24:39,023 INFO  [orderId:] [task-2] c.s.a.l.a.LoggingAspect:   logBefore orderFulfilmentService 
2025-07-30 09:24:39,025 INFO  [orderId:] [http-nio-8080-exec-1] c.s.a.l.a.LoggingAspect:  processOrder  executed in 2020 ns 
2025-07-30 09:24:41,029 INFO  [orderId:] [task-2] c.s.a.l.a.LoggingAspect:  logAfterReturning orderFulfilmentService 
2025-07-30 09:24:41,029 INFO  [orderId:] [task-1] c.s.a.l.a.LoggingAspect:  logAfterReturning sendNotification 
2025-07-30 09:24:41,029 INFO  [orderId:] [task-2] c.s.a.l.a.LoggingAspect:  orderFulfilmentService  executed in 2005 ns 
2025-07-30 09:24:41,030 INFO  [orderId:] [task-1] c.s.a.l.a.LoggingAspect:  sendNotification  executed in 2006 ns
```

```bash
curl --location 'http://localhost:8080/process-order' \
--header 'Content-Type: application/json' \
--data '{
"orderId":"76888766578",
"itemName":"ABC",
"quantity":"10",
"price":"20"
}
'
```

```bssh
ab -n 500 -c 10 -p post_data.json -T application/json http://localhost:8080/order
```
