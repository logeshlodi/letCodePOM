package io.github.logeshlodi.letcode.retry;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import io.github.logeshlodi.letcode.config.Config;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

/**
 * Runs a failed test again, up to {@code retry.count} more times (0 by default).
 *
 * <p>Use retries with care. A retry hides a flaky test instead of fixing it, so the default is 0:
 * a failure on your machine or in the offline CI build is always real. The live-site build sets
 * {@code retry.count=1}, because public demo sites are slow or unreachable now and then and that
 * is not what the tests are checking. Every retry is logged, so flakiness stays visible.
 *
 * <p>TestNG creates one analyzer per test method invocation, so the counter is per run of a test.
 */
public class RetryAnalyzer implements IRetryAnalyzer {

    private static final Logger LOG = LogManager.getLogger(RetryAnalyzer.class);

    private int attempts;

    @Override
    public boolean retry(ITestResult result) {
        if (attempts < maxRetries()) {
            attempts++;
            LOG.warn("Retrying {} (attempt {} of {}) after: {}", result.getMethod().getQualifiedName(),
                    attempts + 1, maxRetries() + 1, result.getThrowable());
            return true;
        }
        return false;
    }

    /** How many extra attempts a failed test gets. */
    protected int maxRetries() {
        return Integer.parseInt(Config.get("retry.count", "0"));
    }
}
