package io.github.logeshlodi.letcode.learning.lesson13_find_elements;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.logeshlodi.letcode.base.LetCodeBase;
import io.github.logeshlodi.letcode.pages.practice.FindElementsPage;
import org.testng.annotations.Test;

/**
 * Module 13: findElements and lists. letcode.in/elements looks a GitHub user up; the test checks
 * the profile picture loaded, and reads the repository links with findElements.
 * Dec 2026: added with the controls lessons. The page exists only online ("live-only" group).
 */
public class FindElementsTest extends LetCodeBase {

    @Test(groups = {"ui", "live", "live-only"}, description = "Search a user: the avatar loads and the repository count matches the links")
    public void searchAGitHubUser() {
        FindElementsPage page = new FindElementsPage(driver()).open().searchUser("ortonikc");

        assertThat(page.avatarLoaded()).as("profile picture loaded").isTrue();
        // The page lists only the first repositories (10 in Dec 2026), not all "Public Repos", so the
        // check is that every link found is one of the user's, and there are no more than the count.
        assertThat(page.repositoryLinks())
                .isNotEmpty()
                .hasSizeLessThanOrEqualTo(page.publicReposShown())
                .allMatch(link -> link.toLowerCase(java.util.Locale.ROOT).startsWith("https://github.com/ortonikc/"));
    }
}
