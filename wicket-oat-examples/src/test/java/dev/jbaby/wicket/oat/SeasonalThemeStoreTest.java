package dev.jbaby.wicket.oat;

import dev.jbaby.wicket.oat.behaviors.OatThemeBehavior;
import org.apache.wicket.markup.Markup;
import org.apache.wicket.markup.html.WebMarkupContainer;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The example app's theme store: Halloween on the 31st of October and Christmas from the 10th of December to New
 * Year's Eve are the default theme for users who haven't chosen one; at other times the configured default,
 * Business here.
 */
class SeasonalThemeStoreTest {

    private static final ZoneId VIENNA = ZoneId.of("Europe/Vienna");

    private WicketTester tester;

    @AfterEach
    void destroyTheTester() {
        if (tester != null) {
            tester.destroy();
        }
    }

    @ParameterizedTest(name = "{0} -> {1}")
    @CsvSource(nullValues = "none", textBlock = """
            2026-10-30, none
            2026-10-31, halloween
            2026-11-01, none
            2026-12-09, none
            2026-12-10, xmas
            2026-12-24, xmas
            2026-12-31, xmas
            2027-01-01, none
            """)
    void givenADay_whenItsSeasonalThemeIsLookedUp_thenItIsHalloweenOnTheThirtyFirstOfOctoberAndXmasFromTheTenthOfDecember(
            LocalDate day, String theme) {
        // given: the day, and its season's theme from the table above

        // when
        OatTheme seasonal = SeasonalThemeStore.seasonalTheme(day);

        // then
        assertThat(seasonal == null ? null : seasonal.getValue()).isEqualTo(theme);
    }

    @Test
    void givenHalloweenAndAUserWithoutAChoice_whenATagWithTheThemeRenders_thenItIsHalloween() {
        // given
        startOn(LocalDate.of(2026, 10, 31));

        // when
        String theme = renderedTheme();

        // then
        assertThat(theme).isEqualTo("halloween");
    }

    @Test
    void givenHalloweenAndAUserWhoChoseNord_whenATagWithTheThemeRenders_thenItIsNord() {
        // given
        startOn(LocalDate.of(2026, 10, 31));
        OatTheme.setCurrent(OatTheme.NORD);

        // when
        String theme = renderedTheme();

        // then
        assertThat(theme).isEqualTo("nord");
    }

    @Test
    void givenHalloweenAndAUserWhoClearedTheirChoice_whenATagWithTheThemeRenders_thenItIsHalloweenAgain() {
        // given
        startOn(LocalDate.of(2026, 10, 31));
        OatTheme.setCurrent(OatTheme.NORD);
        OatTheme.setCurrent(null);

        // when
        String theme = renderedTheme();

        // then
        assertThat(theme).isEqualTo("halloween");
    }

    @Test
    void givenADayInJuneAndAUserWithoutAChoice_whenATagWithTheThemeRenders_thenItIsTheConfiguredDefault() {
        // given
        startOn(LocalDate.of(2026, 6, 15));

        // when
        String theme = renderedTheme();

        // then
        assertThat(theme).isEqualTo("business");
    }

    /** An application whose default theme is Business and whose store's clock stands at noon on the day. */
    private void startOn(LocalDate day) {
        tester = new WicketTester();
        OatSettings.get(tester.getApplication())
                .setDefaultTheme(OatTheme.BUSINESS)
                .setThemeStore(new SeasonalThemeStore(Clock.fixed(day.atTime(12, 0).atZone(VIENNA).toInstant(), VIENNA)));
    }

    private String renderedTheme() {
        WebMarkupContainer container = new WebMarkupContainer("html");
        container.add(new OatThemeBehavior());
        tester.startComponentInPage(container, Markup.of("<div wicket:id='html'></div>"));
        return tester.getTagByWicketId("html").getAttribute("data-theme");
    }
}
