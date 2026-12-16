package dev.jbaby.wicket.oat;

import dev.jbaby.wicket.oat.behaviors.OatModeBehavior;
import dev.jbaby.wicket.oat.components.OatModeSwitcher;
import dev.jbaby.wicket.oat.components.OatThemeSwitcher;
import jakarta.servlet.http.Cookie;
import org.apache.wicket.markup.Markup;
import org.apache.wicket.markup.html.WebMarkupContainer;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * OatMode: light, dark or the system's, the user's choice or the application's default, stored apart from the
 * theme in its own long-lived cookie.
 */
class OatModeTest {

    /** Dark, the second of the switcher's modes. */
    private static final String CHOOSE_DARK = "switcher:choices:1:link";

    private final WicketTester tester = new WicketTester();

    @Test
    void givenAUserWithoutAChoice_whenATagWithTheModeRenders_thenItFollowsTheSystem() {
        // given: no choice, and the default default

        // when
        String mode = modeRenderedBy(new OatModeBehavior());

        // then
        assertThat(mode).isEqualTo("system");
    }

    @Test
    void givenDarkAsTheDefault_whenATagWithTheModeRendersForAUserWithoutAChoice_thenItIsDark() {
        // given
        OatSettings.get(tester.getApplication()).setDefaultMode(OatMode.DARK);

        // when
        String mode = modeRenderedBy(new OatModeBehavior());

        // then
        assertThat(mode).isEqualTo("dark");
    }

    @Test
    void givenDarkChosen_whenATagPinnedToLightRenders_thenItIsLight() {
        // given
        OatMode.setCurrent(OatMode.DARK);

        // when
        String mode = modeRenderedBy(new OatModeBehavior(OatMode.LIGHT));

        // then
        assertThat(mode).isEqualTo("light");
    }

    @Test
    void givenTheSwitcherWithSystemCurrent_whenRendered_thenEachModeIsALinkNamedByItsLabelAndSystemIsMarked() {
        // given: no choice

        // when
        tester.startComponentInPage(new OatModeSwitcher("switcher"));

        // then
        List<TagTester> links = TagTester.createTagsByAttribute(tester.getLastResponseAsString(), "wicket:id", "link", false);
        assertThat(links).extracting(link -> link.getAttribute("aria-label")).containsExactly("Light", "Dark", "System");
        assertThat(links).extracting(link -> link.getAttribute("aria-current")).containsExactly(null, null, "true");
    }

    @Test
    void givenAGermanUser_whenTheSwitcherRenders_thenTheModesAreNamedInGerman() {
        // given
        tester.getSession().setLocale(Locale.GERMAN);

        // when
        tester.startComponentInPage(new OatModeSwitcher("switcher"));

        // then
        List<TagTester> links = TagTester.createTagsByAttribute(tester.getLastResponseAsString(), "wicket:id", "link", false);
        assertThat(links).extracting(link -> link.getAttribute("aria-label")).containsExactly("Hell", "Dunkel", "System");
    }

    @Test
    void givenTheSwitcher_whenDarkIsChosen_thenItIsStoredInALongLivedHttpOnlyCookieOfItsOwn() {
        // given
        tester.startComponentInPage(new OatModeSwitcher("switcher"));

        // when
        tester.clickLink(CHOOSE_DARK);

        // then
        Cookie cookie = cookie("oat-mode");
        assertThat(cookie.getValue()).isEqualTo("dark");
        assertThat(cookie.getMaxAge()).isEqualTo(365 * 24 * 60 * 60);
        assertThat(cookie.isHttpOnly()).isTrue();
        assertThat(cookie("oat-theme")).isNull();
    }

    @Test
    void givenANewSessionWithLightInTheCookie_whenATagWithTheModeRenders_thenItIsLight() {
        // given
        tester.getRequest().addCookie(new Cookie("oat-mode", "light"));

        // when
        String mode = modeRenderedBy(new OatModeBehavior());

        // then
        assertThat(mode).isEqualTo("light");
    }

    @Test
    void givenAnUnknownModeInTheCookie_whenATagWithTheModeRenders_thenItHasTheDefault() {
        // given
        tester.getRequest().addCookie(new Cookie("oat-mode", "sepia"));

        // when
        String mode = modeRenderedBy(new OatModeBehavior());

        // then
        assertThat(mode).isEqualTo("system");
    }

    @Test
    void givenSessionStoresForThemeAndMode_whenBothAreChosen_thenEachKeepsItsOwnChoice() {
        // given
        OatSettings.get(tester.getApplication())
                .setThemeStore(new SessionPreferenceStore("oat-theme"))
                .setModeStore(new SessionPreferenceStore("oat-mode"));
        tester.startComponentInPage(new OatThemeSwitcher("switcher"));
        tester.clickLink("switcher:choices:1:link");
        tester.startComponentInPage(new OatModeSwitcher("switcher"));

        // when
        tester.clickLink(CHOOSE_DARK);

        // then
        assertThat(OatTheme.current()).isEqualTo(OatTheme.HARBOR);
        assertThat(OatMode.current()).isEqualTo(OatMode.DARK);
    }

    /** Renders a tag with the behavior and returns its data-mode. */
    private String modeRenderedBy(OatModeBehavior behavior) {
        WebMarkupContainer container = new WebMarkupContainer("html");
        container.add(behavior);
        tester.startComponentInPage(container, Markup.of("<div wicket:id='html'></div>"));
        return tester.getTagByWicketId("html").getAttribute("data-mode");
    }

    /** The cookie with the name set by the last response or the redirect before it. */
    private Cookie cookie(String name) {
        return Stream.concat(tester.getPreviousResponses().stream(), Stream.of(tester.getLastResponse()))
                .flatMap(response -> response.getCookies().stream())
                .filter(cookie -> cookie.getName().equals(name))
                .reduce((first, second) -> second)
                .orElse(null);
    }
}
