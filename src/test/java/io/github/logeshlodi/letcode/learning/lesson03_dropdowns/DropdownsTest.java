package io.github.logeshlodi.letcode.learning.lesson03_dropdowns;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.logeshlodi.letcode.pages.practice.DropdownPage;
import io.github.logeshlodi.letcode.base.LetCodeBase;
import org.testng.annotations.Test;

/** Module 3: the Select class: by visible text, by index, by value, and multiple selection. */
public class DropdownsTest extends LetCodeBase {

    @Test(groups = {"ui", "live"}, description = "selectByVisibleText")
    public void selectByVisibleText() {
        DropdownPage page = new DropdownPage(driver()).open().selectFruitByVisibleText("Apple");
        assertThat(page.messageUnder("fruits")).isEqualTo("You have selected Apple");
    }

    @Test(groups = {"ui", "live"}, description = "isMultiple and selecting several options")
    public void selectMultiple() {
        DropdownPage page = new DropdownPage(driver()).open();
        assertThat(page.isHeroListMultiple()).isTrue();
        page.selectHeroes("Ant-Man", "Batman", "Iron Man");
        assertThat(page.selectedHeroes()).containsExactly("Ant-Man", "Batman", "Iron Man");
    }

    @Test(groups = {"ui", "live"}, description = "getOptions and selectByIndex")
    public void lastOptionByIndex() {
        DropdownPage page = new DropdownPage(driver()).open();
        assertThat(page.allLanguages()).containsExactly("JavaScript", "Java", "Python", "Swift", "C#");
        page.selectLastLanguage();
        assertThat(page.messageUnder("lang")).isEqualTo("You have selected C#");
    }

    @Test(groups = {"ui", "live"}, description = "selectByValue and getFirstSelectedOption")
    public void selectByValue() {
        assertThat(new DropdownPage(driver()).open().selectCountryByValue("India").selectedCountry()).isEqualTo("India");
    }
}
