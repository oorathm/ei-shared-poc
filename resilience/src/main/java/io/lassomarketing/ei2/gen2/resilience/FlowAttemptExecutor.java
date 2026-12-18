package io.lassomarketing.ei2.gen2.resilience;

import java.util.function.Supplier;

public interface FlowAttemptExecutor {
    String run(Supplier<String> attempt);
}
