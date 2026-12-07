package dev.jbaby.wicket.oat.components;

import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** OatMobileLayout: a mobile app's page, its content in a main area and its tab bar after it. */
class OatMobileLayoutTest {

    private final WicketTester tester = new WicketTester();

    @Test
    void givenAPageOnTheMobileLayout_whenRendered_thenTheContentIsInTheMainAreaAndTheBarAfterIt() {
        // given: MobileTestPage, whose content is a "Content" paragraph

        // when
        tester.startPage(MobileTestPage.Today.class);

        // then
        String html = tester.getLastResponseAsString();
        assertThat(html).contains("<main class=\"oat-mobile-main\" id=\"oat-main\">");
        assertThat(html.indexOf("<p>Content</p>")).isBetween(html.indexOf("<main"), html.indexOf("</main>"));
        assertThat(html.indexOf("<nav")).isGreaterThan(html.indexOf("</main>"));
    }

    @Test
    void givenAPageOnTheMobileLayout_whenRendered_thenTheViewportCoversTheScreenSoTheBarCanKeepClearOfAPhonesHomeIndicator() {
        // given: MobileTestPage

        // when
        tester.startPage(MobileTestPage.Today.class);

        // then
        assertThat(tester.getLastResponseAsString())
                .contains("<meta name=\"viewport\" content=\"width=device-width, initial-scale=1, viewport-fit=cover\"/>");
    }

    @Test
    void givenAPageOnTheMobileLayout_whenRendered_thenTheBarHasAnIdSoAnAjaxRequestCanUpdateItsBadges() {
        // given: MobileTestPage

        // when
        tester.startPage(MobileTestPage.Today.class);

        // then
        assertThat(tester.getTagByWicketId("bottomNav").getAttribute("id")).isNotBlank();
    }

    @Test
    void givenAPageOnTheMobileLayout_whenRendered_thenItHasALanguageAndTheApplicationsTitle() {
        // given: MobileTestPage

        // when
        tester.startPage(MobileTestPage.Today.class);

        // then
        assertThat(tester.getTagByWicketId("html").getAttribute("lang")).isNotBlank();
        assertThat(tester.getTagByWicketId("appTitle").getValue()).isEqualTo("Wicket Oat Application");
    }
}
