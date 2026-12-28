package io.github.logeshlodi.letcode.learning.lesson18_forms;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.logeshlodi.letcode.base.LetCodeBase;
import io.github.logeshlodi.letcode.pages.practice.FormsPage;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

/**
 * Module 18: a whole form, data-driven: each row of src/test/resources/testdata/form-data.xlsx
 * fills letcode.in/forms once (text, e-mail, phone, two dropdowns, a date, a radio button and a
 * check box). The browser's own validation then says whether the form could be sent. Nothing is
 * submitted. Dec 2026: added with the controls lessons ("live-only": no local copy). All the data
 * is made up, with example.com addresses.
 */
public class FormsTest extends LetCodeBase {

    @BeforeClass(alwaysRun = true)
    public void setData() {
        fileName = "form-data";
    }

    @Test(dataProvider = "data", groups = {"ui", "live", "live-only"}, description = "Fill every field from one Excel row")
    public void fillTheWholeForm(String firstName, String lastName, String email, String countryCode, String phone,
                                 String line1, String line2, String state, String postalCode, String country,
                                 String dateOfBirth, String gender) {
        FormsPage page = new FormsPage(driver()).open();
        assertThat(page.isValid()).as("empty required fields: not valid yet").isFalse();

        page.fillName(firstName, lastName)
                .fillContact(email, countryCode, phone)
                .fillAddress(line1, line2, state, postalCode, country)
                .fillDateOfBirth(dateOfBirth)
                .chooseGender(gender)
                .agreeToTerms();

        assertThat(page.isGenderSelected(gender)).isTrue();
        assertThat(page.isValid()).as("every required field filled and every pattern met").isTrue();
    }

    @Test(groups = {"ui", "live", "live-only"}, description = "The browser rejects an e-mail without a domain")
    public void invalidEmail() {
        FormsPage page = new FormsPage(driver()).open();

        assertThat(page.validationMessage("email")).as("the page starts with 'hello@'").isNotBlank();
    }
}
