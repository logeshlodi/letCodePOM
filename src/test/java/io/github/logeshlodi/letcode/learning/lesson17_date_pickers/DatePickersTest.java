package io.github.logeshlodi.letcode.learning.lesson17_date_pickers;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import io.github.logeshlodi.letcode.base.LetCodeBase;
import io.github.logeshlodi.letcode.pages.practice.CalendarPage;
import io.github.logeshlodi.letcode.pages.practice.DatePickerWidgetPage;
import org.testng.annotations.Test;

/**
 * Module 17: date pickers. A native date field (letcode.in/calendar) is typed into; a calendar
 * widget (jQuery UI's demo, as many sites use) is clicked through month by month.
 * Dec 2026: added with the controls lessons ("live-only": no local copy).
 */
public class DatePickersTest extends LetCodeBase {

    @Test(groups = {"ui", "live", "live-only"}, description = "Type a date into a native date field")
    public void nativeDateField() {
        LocalDate birthday = LocalDate.of(1995, 4, 12);

        assertThat(new CalendarPage(driver()).open().typeDate(birthday).value()).isEqualTo("1995-04-12");
    }

    @Test(groups = {"ui", "live", "live-only"}, description = "Set a native date field with JavaScript")
    public void nativeDateFieldWithScript() {
        assertThat(new CalendarPage(driver()).open().setDateWithScript(LocalDate.of(2000, 1, 31)).value())
                .isEqualTo("2000-01-31");
    }

    @Test(groups = {"ui", "live", "live-only"}, description = "Click a date two months ahead in a calendar widget")
    public void calendarWidget() {
        LocalDate date = LocalDate.now().plusMonths(2).withDayOfMonth(15);

        String value = new DatePickerWidgetPage(driver()).open().pick(date).value();

        assertThat(value).isEqualTo(date.format(DateTimeFormatter.ofPattern("MM/dd/yyyy")));
    }
}
