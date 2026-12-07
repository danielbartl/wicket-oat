package dev.jbaby.wicket.oat.app;

import org.apache.wicket.protocol.http.WebApplication;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The breadcrumb demo: a short trail, and a long one of seven levels showing the first and the last two, with the
 * ones in between in a menu.
 */
@SpringBootTest
class BreadcrumbPageTest {

    @Autowired
    private WebApplication wicketApp;

    private WicketTester tester;

    @BeforeEach
    void aTesterForTheExampleApp() {
        tester = new WicketTester(wicketApp);
    }

    @Test
    void givenTheShortTrail_whenOpened_thenItIsANavNamedBreadcrumbStartingAtHome() {
        // given: the page

        // when
        tester.startPage(BreadcrumbPage.class);

        // then
        TagTester breadcrumb = tester.getTagByWicketId("breadcrumb");
        assertThat(breadcrumb.getAttribute("aria-label")).isEqualTo("Breadcrumb");
        assertThat(breadcrumb.getChild("wicket:id", "label").getValue()).isEqualTo("Home");
    }

    @Test
    void givenTheLongTrail_whenOpened_thenTheMiddleFourLevelsAreInAMenuAndTheTrailHasANameOfItsOwn() {
        // given: the page

        // when
        tester.startPage(BreadcrumbPage.class);

        // then
        TagTester trail = tester.getTagByWicketId("longBreadcrumb");
        TagTester menu = trail.getChild("wicket:id", "menu");
        assertThat(trail.getAttribute("aria-label")).isEqualTo("Folders");
        assertThat(labels(trail)).containsExactly("Home", "Projects", "2026", "Wicket Oat", "Docs", "Components", "Breadcrumb");
        assertThat(labels(menu)).containsExactly("Projects", "2026", "Wicket Oat", "Docs");
    }

    private static List<String> labels(TagTester tag) {
        return TagTester.createTagsByAttribute(tag.getMarkup(), "wicket:id", "label", false).stream().map(TagTester::getValue).toList();
    }
}
