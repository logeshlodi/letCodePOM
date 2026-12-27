package io.github.logeshlodi.letcode.learning.lesson06_waits;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;

import io.github.logeshlodi.letcode.pages.practice.WaitsPage;
import io.github.logeshlodi.letcode.base.LetCodeBase;
import org.testng.annotations.Test;

/**
 * Module 6: synchronisation. The alert arrives 4.5 seconds after the click.
 *
 * <p>Waits, in order of preference: explicit waits (WebDriverWait or FluentWait) on a specific
 * condition; never Thread.sleep; and no implicit wait in this framework, because implicit and
 * explicit waits interact badly when mixed.
 */
public class WaitsTest extends LetCodeBase {

    private static final String MESSAGE = "Finally I'm here, just to say Hi :)";

    @Test(groups = {"ui", "live"}, description = "WebDriverWait until an alert is present")
    public void explicitWait() {
        assertThat(new WaitsPage(driver()).open().clickForDelayedAlert().acceptAlertWithExplicitWait()).isEqualTo(MESSAGE);
    }

    @Test(groups = {"ui", "live"}, description = "FluentWait with a custom timeout and polling interval")
    public void fluentWait() {
        String text = new WaitsPage(driver()).open().clickForDelayedAlert()
                .acceptAlertWithFluentWait(Duration.ofSeconds(8), Duration.ofMillis(250));
        assertThat(text).isEqualTo(MESSAGE);
    }
}
