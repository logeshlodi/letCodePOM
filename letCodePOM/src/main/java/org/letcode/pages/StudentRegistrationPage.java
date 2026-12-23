package org.letcode.pages;

import org.letcode.config.PracticePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * Student registration form: demoqa.com/automation-practice-form, or practice-site/student-form.html.
 *
 * <p>It replaces the inline locators of the old RegisterStudentTest, which also needed an
 * Adblock Plus extension file in the repo to get past adverts. The page object scrolls and
 * clicks around overlays instead, so no third-party extension is needed.
 */
public class StudentRegistrationPage extends BasePage {

    private final By firstName = By.id("firstName");
    private final By lastName = By.id("lastName");
    private final By email = By.id("userEmail");
    private final By mobile = By.id("userNumber");
    private final By address = By.id("currentAddress");
    private final By submit = By.id("submit");
    private final By confirmationTitle = By.id("example-modal-sizes-title-lg");
    private final By closeConfirmation = By.id("closeLargeModal");

    public StudentRegistrationPage(WebDriver driver) {
        super(driver);
    }

    public StudentRegistrationPage open() {
        driver.get(PracticePage.STUDENT_FORM.url());
        visible(firstName);
        return this;
    }

    /** Fills the required fields and the address. */
    public StudentRegistrationPage fill(Student student) {
        type(firstName, student.firstName());
        type(lastName, student.lastName());
        type(email, student.email());
        chooseGender(student.gender());
        type(mobile, student.mobile());
        type(address, student.address());
        return this;
    }

    /**
     * The radio input is hidden behind its label on demoqa, so a normal click on the input
     * is refused as "element click intercepted". Clicking the label is what a user does.
     */
    public StudentRegistrationPage chooseGender(String gender) {
        click(By.xpath("//label[normalize-space()='" + gender + "' and starts-with(@for,'gender-radio')]"));
        return this;
    }

    /**
     * Submits the form. demoqa can cover the button with an advert or a footer, so this is one of
     * the few places where a JavaScript click is the right tool: see {@link BasePage#jsClick(By)}.
     */
    public StudentRegistrationPage submit() {
        jsClick(submit);
        return this;
    }

    /** The title of the confirmation dialog, or an empty string if it did not appear. */
    public String getConfirmationTitle() {
        try {
            return text(confirmationTitle);
        } catch (org.openqa.selenium.TimeoutException e) {
            return "";
        }
    }

    public StudentRegistrationPage closeConfirmation() {
        jsClick(closeConfirmation);
        wait.until(ExpectedConditions.invisibilityOfElementLocated(confirmationTitle));
        return this;
    }

    /** One student's details, as read from a row of the test-data workbook. */
    public record Student(String firstName, String lastName, String email, String gender, String mobile, String address) {
    }
}
