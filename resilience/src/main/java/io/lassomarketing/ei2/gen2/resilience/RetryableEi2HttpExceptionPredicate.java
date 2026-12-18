package io.lassomarketing.ei2.gen2.resilience;

import io.lassomarketing.ei2.gen2.http.Ei2HttpException;

import java.util.function.Predicate;

public class RetryableEi2HttpExceptionPredicate implements Predicate<Throwable> {
    @Override
    public boolean test(Throwable throwable) {
        return throwable instanceof Ei2HttpException ex && ex.retryable();
    }
}
