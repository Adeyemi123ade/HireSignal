package com.hiresignal.infrastructure.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * Async thread pool configuration for HireSignal.
 *
 * <p>Defines named executors for specific async workloads to prevent
 * thread starvation and enable independent scaling per workload type.
 *
 * <p>Named executors:
 * <ul>
 *   <li>{@code taskExecutor} — default Spring async executor (general purpose)</li>
 *   <li>{@code aiTaskExecutor} — AI inference calls (long-running, lower concurrency)</li>
 *   <li>{@code cloudinaryTaskExecutor} — video/media uploads (I/O bound)</li>
 *   <li>{@code emailTaskExecutor} — email dispatch (fire-and-forget)</li>
 * </ul>
 */
@Slf4j
@Configuration
public class AsyncConfig implements AsyncConfigurer {

    // ── Default Executor ─────────────────────────────────────────────────────

    @Override
    @Bean(name = "taskExecutor")
    public Executor getAsyncExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(5);
        executor.setMaxPoolSize(20);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("hiresignal-async-");
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(30);
        executor.initialize();
        log.info("Default async executor initialized — core=5 max=20 queue=100");
        return executor;
    }

    // ── AI Inference Executor ─────────────────────────────────────────────────

    @Bean(name = "aiTaskExecutor")
    public Executor aiTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(3);
        executor.setMaxPoolSize(10);
        executor.setQueueCapacity(50);
        executor.setThreadNamePrefix("hiresignal-ai-");
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(60);  // AI calls need longer shutdown grace
        executor.initialize();
        log.info("AI async executor initialized — core=3 max=10 queue=50");
        return executor;
    }

    // ── Cloudinary / Media Upload Executor ───────────────────────────────────

    @Bean(name = "cloudinaryTaskExecutor")
    public Executor cloudinaryTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(8);
        executor.setQueueCapacity(25);
        executor.setThreadNamePrefix("hiresignal-media-");
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(120); // Allow in-flight uploads to finish
        executor.initialize();
        log.info("Cloudinary async executor initialized — core=2 max=8 queue=25");
        return executor;
    }

    // ── Email Dispatch Executor ───────────────────────────────────────────────

    @Bean(name = "emailTaskExecutor")
    public Executor emailTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(5);
        executor.setQueueCapacity(200);
        executor.setThreadNamePrefix("hiresignal-email-");
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.DiscardOldestPolicy());
        executor.setWaitForTasksToCompleteOnShutdown(false); // Non-critical
        executor.initialize();
        log.info("Email async executor initialized — core=2 max=5 queue=200");
        return executor;
    }

    @Override
    public org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler getAsyncUncaughtExceptionHandler() {
        return (ex, method, params) ->
                log.error("Uncaught async exception in method [{}]: {}", method.getName(), ex.getMessage(), ex);
    }
}
