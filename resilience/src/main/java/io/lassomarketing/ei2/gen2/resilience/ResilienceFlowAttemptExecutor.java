package io.lassomarketing.ei2.gen2.resilience;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.stereotype.Component;

import java.util.function.Supplier;

@Component
public class ResilienceFlowAttemptExecutor implements FlowAttemptExecutor {

    /** Resilience4j instance name — configured in each platform application.yaml. */
    public static final String INSTANCE = "advertiserFlow";

    @Override
    @CircuitBreaker(name = INSTANCE)
    @Retry(name = INSTANCE)
    public String run(Supplier<String> attempt) {
        return attempt.get();
    }
}
