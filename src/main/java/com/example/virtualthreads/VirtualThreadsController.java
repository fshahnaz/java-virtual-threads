package com.example.virtualthreads;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@RestController
@RequestMapping("/api")
public class VirtualThreadsController {

    @GetMapping("/hello")
    public String hello() {
        return "Hello from Virtual Threads! Thread: " + Thread.currentThread();
    }

    @GetMapping("/thread-info")
    public ThreadInfo getThreadInfo() {
        Thread currentThread = Thread.currentThread();
        return new ThreadInfo(
            currentThread.getName(),
            currentThread.isVirtual(),
            currentThread.threadId()
        );
    }

    @GetMapping("/simulate-work")
    public WorkResult simulateWork(@RequestParam(defaultValue = "100") int delayMs) {
        Instant start = Instant.now();
        Thread currentThread = Thread.currentThread();
        
        try {
            Thread.sleep(delayMs);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        Duration duration = Duration.between(start, Instant.now());
        
        return new WorkResult(
            currentThread.getName(),
            currentThread.isVirtual(),
            delayMs,
            duration.toMillis()
        );
    }

    @GetMapping("/compare-threads")
    public ComparisonResult compareThreads(@RequestParam(defaultValue = "100") int taskCount) {
        Instant start = Instant.now();
        
        try (ExecutorService virtualExecutor = Executors.newVirtualThreadPerTaskExecutor()) {
            List<CompletableFuture<Void>> futures = new ArrayList<>();
            
            for (int i = 0; i < taskCount; i++) {
                CompletableFuture<Void> future = CompletableFuture.runAsync(() -> {
                    try {
                        Thread.sleep(100);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }, virtualExecutor);
                futures.add(future);
            }
            
            CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
        }
        
        Duration virtualDuration = Duration.between(start, Instant.now());
        
        Instant platformStart = Instant.now();
        try (ExecutorService platformExecutor = Executors.newFixedThreadPool(200)) {
            List<CompletableFuture<Void>> futures = new ArrayList<>();
            
            for (int i = 0; i < taskCount; i++) {
                CompletableFuture<Void> future = CompletableFuture.runAsync(() -> {
                    try {
                        Thread.sleep(100);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }, platformExecutor);
                futures.add(future);
            }
            
            CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
        }
        
        Duration platformDuration = Duration.between(platformStart, Instant.now());
        
        return new ComparisonResult(
            taskCount,
            virtualDuration.toMillis(),
            platformDuration.toMillis(),
            platformDuration.toMillis() - virtualDuration.toMillis()
        );
    }

    record ThreadInfo(String name, boolean isVirtual, long threadId) {}
    
    record WorkResult(String threadName, boolean isVirtual, int requestedDelayMs, long actualDurationMs) {}
    
    record ComparisonResult(int taskCount, long virtualThreadsMs, long platformThreadsMs, long differenceMs) {}
}
