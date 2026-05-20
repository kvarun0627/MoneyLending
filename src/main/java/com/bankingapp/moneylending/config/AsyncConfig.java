package com.bankingapp.moneylending.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

@Configuration
public class AsyncConfig implements AsyncConfigurer {

    @Override
    public Executor getAsyncExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(5);      // always 5 threads ready
        executor.setMaxPoolSize(20);      // max 20 threads under load
        executor.setQueueCapacity(100);   // queue 100 tasks if all threads busy
        executor.setThreadNamePrefix("async-notification-");
        executor.initialize();
        return executor;
    }
}
