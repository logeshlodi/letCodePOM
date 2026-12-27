package io.github.logeshlodi.letcode.retry;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.atomic.AtomicInteger;

import org.testng.Reporter;
import org.testng.annotations.Test;

/** Checks the retry set-up without a browser. */
public class RetryTest {

    private static final AtomicInteger RUNS = new AtomicInteger();

    /** A fixed single retry, so this demo does not depend on the retry.count setting. */
    public static class RetryOnce extends RetryAnalyzer {
        @Override
        protected int maxRetries() {
            return 1;
        }
    }

    @Test(groups = "unit", description = "The transformer gives every test the RetryAnalyzer")
    public void everyTestHasTheRetryAnalyzer() {
        var result = Reporter.getCurrentTestResult();
        assertThat(result.getMethod().getRetryAnalyzer(result)).isInstanceOf(RetryAnalyzer.class);
    }

    /**
     * Fails on its first run and passes on the retry. In the report the first attempt shows as
     * skipped ("retried") and the second as passed, so a flaky test is still visible.
     */
    @Test(groups = "unit", retryAnalyzer = RetryOnce.class, description = "A test that fails once passes on its retry")
    public void failsOnceThenPasses() {
        assertThat(RUNS.incrementAndGet()).as("first run fails on purpose").isGreaterThan(1);
    }
}
