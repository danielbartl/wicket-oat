package dev.jbaby.wicket.oat.app;

import org.apache.wicket.protocol.http.WebApplication;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

/**
 * The badge demo: variants, outline, and a label made a badge by BadgeBehavior.
 */
@SpringBootTest
class BadgePageTest {

    @Autowired
    private WebApplication wicketApp;

    private WicketTester tester;

    @BeforeEach
    void aTesterForTheExampleApp() {
        tester = new WicketTester(wicketApp);
    }

    @Test
    void givenTheBadgeDemo_whenOpened_thenItsBadgesAreBadgesInTheirVariants() {
        // given: the page

        // when
        tester.startPage(BadgePage.class);

        // then
        assertThat(Stream.of("successBadge", "dangerBadge", "outlineBadge", "customBehaviorBadge").map(tester::getTagByWicketId))
                .extracting(badge -> badge.getAttribute("class"), badge -> badge.getAttribute("data-variant"))
                .containsExactly(tuple("badge", "success"), tuple("badge", "danger"), tuple("badge outline", "secondary"), tuple("badge", "success"));
    }

}
