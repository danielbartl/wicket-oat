package dev.jbaby.wicket.oat.app;

import org.apache.wicket.protocol.http.WebApplication;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The theme page, on a day in June, outside the seasons, so the app's default theme Business applies: buttons to
 * choose a theme, among them a custom Ocean theme, a card pinned to Light, and the app's compact density beside a
 * part pinned to the default one.
 */
@SpringBootTest
@Import(ThemePageTest.OutOfSeason.class)
class ThemePageTest {

    @Autowired
    private WebApplication wicketApp;

    private WicketTester tester;

    @BeforeEach
    void aTesterForTheExampleApp() {
        tester = new WicketTester(wicketApp);
    }

    @Test
    void givenAUserWithoutAChoice_whenTheThemePageIsOpened_thenItIsInBusinessAndSaysSoInThePageAndTheTopBar() {
        // given: the default theme, Business

        // when
        tester.startPage(ThemePage.class);

        // then
        assertThat(htmlTag().getAttribute("data-theme")).isEqualTo("business");
        assertThat(tester.getTagByWicketId("currentTheme").getValue()).isEqualTo("Business (business)");
        assertThat(topBarsTheme()).isEqualTo("💼 Business");
    }

    @Test
    void givenACardPinnedToLight_whenTheThemePageIsOpened_thenItIsLightInsideTheBusinessPage() {
        // given: the page's pinned card

        // when
        tester.startPage(ThemePage.class);

        // then
        assertThat(tester.getTagByWicketId("pinnedCard").getAttribute("data-theme")).isEqualTo("light");
    }

    @Test
    void givenACompactApp_whenTheThemePageIsOpened_thenThePageIsCompactWithOnePartPinnedToTheDefaultDensity() {
        // given: the app's compact density

        // when
        tester.startPage(ThemePage.class);

        // then
        assertThat(htmlTag().getAttribute("data-density")).isEqualTo("compact");
        assertThat(tester.getTagByWicketId("defaultTable").getAttribute("data-density")).isEqualTo("default");
        assertThat(tester.getTagByWicketId("compactTable").getAttribute("data-density")).isEqualTo("compact");
    }

    @Test
    void givenTheThemePage_whenMidnightIsChosen_thenTheTopBarShowsMidnight() {
        // given
        tester.startPage(ThemePage.class);

        // when
        tester.clickLink("useMidnight");

        // then
        assertThat(topBarsTheme()).isEqualTo("🌌 Midnight");
    }

    @Test
    void givenTheThemePage_whenBusinessIsChosen_thenThePageIsInBusiness() {
        // given
        tester.startPage(ThemePage.class);

        // when
        tester.clickLink("useBusiness");

        // then
        assertThat(htmlTag().getAttribute("data-theme")).isEqualTo("business");
        assertThat(tester.getTagByWicketId("currentTheme").getValue()).isEqualTo("Business (business)");
    }

    @Test
    void givenTheThemePage_whenTheCustomOceanThemeIsChosen_thenThePageIsInOceanButThePinnedCardStaysLight() {
        // given
        tester.startPage(ThemePage.class);

        // when
        tester.clickLink("useOcean");

        // then
        assertThat(htmlTag().getAttribute("data-theme")).isEqualTo("ocean");
        assertThat(tester.getTagByWicketId("currentTheme").getValue()).isEqualTo("Ocean (ocean)");
        assertThat(tester.getTagByWicketId("pinnedCard").getAttribute("data-theme")).isEqualTo("light");
    }

    @Test
    void givenOceanChosen_whenTheDefaultIsChosenAgain_thenThePageIsInBusinessAgain() {
        // given
        tester.startPage(ThemePage.class);
        tester.clickLink("useOcean");

        // when
        tester.clickLink("useDefault");

        // then
        assertThat(htmlTag().getAttribute("data-theme")).isEqualTo("business");
    }

    private TagTester htmlTag() {
        return TagTester.createTagByName(tester.getLastResponseAsString(), "html");
    }

    /** The theme the top bar's theme menu shows. */
    private String topBarsTheme() {
        return tester.getTagByWicketId("theme").getChild("wicket:id", "link").getChild("wicket:id", "theme").getValue();
    }

    /** A day without a seasonal theme, so the configured default applies. */
    @TestConfiguration(proxyBeanMethods = false)
    static class OutOfSeason {

        @Bean
        @Primary
        Clock juneClock() {
            return Clock.fixed(Instant.parse("2026-06-15T10:00:00Z"), ZoneOffset.UTC);
        }
    }
}
