package dev.jbaby.wicket.oat;

import dev.jbaby.wicket.oat.behaviors.OatThemeBehavior;
import dev.jbaby.wicket.oat.components.OatThemeSwitcher;
import jakarta.servlet.http.Cookie;
import org.apache.wicket.markup.Markup;
import org.apache.wicket.markup.html.WebMarkupContainer;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

/**
 * OatTheme: the theme a user sees, their choice or the application's default, stored in a long-lived cookie or in
 * the session. Themes of your own can be added beside the built-in ones.
 */
class OatThemeTest {

    /** Nord, the fourth theme of the switcher's list of built-in themes. */
    private static final String CHOOSE_NORD = "switcher:themes:3:link";
    /** Clay, the ninth. */
    private static final String CHOOSE_CLAY = "switcher:themes:8:link";

    private final WicketTester tester = new WicketTester();

    // --- Which theme a user sees ---

    @Test
    void givenAUserWithoutAChoice_whenATagWithTheThemeRenders_thenItHasTheDefaultThemeDark() {
        // given: no choice, and the default default

        // when
        String theme = themeRenderedBy(new OatThemeBehavior());

        // then
        assertThat(theme).isEqualTo("dark");
    }

    @Test
    void givenLightAsTheDefault_whenATagWithTheThemeRendersForAUserWithoutAChoice_thenItIsLight() {
        // given
        OatSettings.get(tester.getApplication()).setDefaultTheme(OatTheme.LIGHT);

        // when
        String theme = themeRenderedBy(new OatThemeBehavior());

        // then
        assertThat(theme).isEqualTo("light");
    }

    @Test
    void givenNoDefaultTheme_whenATagWithTheThemeRenders_thenItHasNoThemeSoOatFollowsTheBrowser() {
        // given
        OatSettings.get(tester.getApplication()).setDefaultTheme(null);

        // when
        String theme = themeRenderedBy(new OatThemeBehavior());

        // then
        assertThat(theme).isNull();
    }

    @Test
    void givenLightChosen_whenATagPinnedToMidnightRenders_thenItIsMidnight() {
        // given
        OatTheme.setCurrent(OatTheme.LIGHT);

        // when
        String theme = themeRenderedBy(new OatThemeBehavior(OatTheme.MIDNIGHT));

        // then
        assertThat(theme).isEqualTo("midnight");
    }

    // --- Themes ---

    @Test
    void givenAThemeOfItsOwnAdded_whenAUserChoosesItAndATagRenders_thenItHasThatTheme() {
        // given
        OatTheme brand = new OatTheme("brand", "Brand");
        OatSettings.get(tester.getApplication()).addTheme(brand);
        OatTheme.setCurrent(brand);

        // when
        String theme = themeRenderedBy(new OatThemeBehavior());

        // then
        assertThat(theme).isEqualTo("brand");
    }

    @Test
    void givenTheBuiltInThemes_whenLookedUp_thenTheBusinessThemesAreTheLastTwoAndFoundByName() {
        // given
        OatSettings settings = OatSettings.get(tester.getApplication());

        // when
        OatTheme business = settings.findTheme("business");

        // then
        assertThat(business).isEqualTo(OatTheme.BUSINESS);
        assertThat(settings.findTheme("business-dark")).isEqualTo(OatTheme.BUSINESS_DARK);
        assertThat(OatTheme.builtIns()).endsWith(OatTheme.BUSINESS, OatTheme.BUSINESS_DARK);
    }

    @ParameterizedTest(name = "\"{0}\"")
    @ValueSource(strings = {"Brand Theme", "x\" onclick=\"y"})
    void givenANameThatIsNotLowerCaseLettersDigitsAndDashes_whenAThemeIsMadeOfIt_thenItIsRejected(String name) {
        // given: a name that would be unsafe or invalid as an attribute's value

        // when
        Throwable thrown = catchThrowable(() -> new OatTheme(name, "Brand"));

        // then
        assertThat(thrown).isInstanceOf(IllegalArgumentException.class);
    }

    // --- Storing the choice ---

    @Test
    void givenTheSwitcher_whenNordIsChosen_thenItIsStoredInALongLivedHttpOnlyCookie() {
        // given
        tester.startComponentInPage(new OatThemeSwitcher("switcher"));

        // when
        tester.clickLink(CHOOSE_NORD);

        // then
        Cookie cookie = themeCookie();
        assertThat(cookie.getValue()).isEqualTo("nord");
        assertThat(cookie.getMaxAge()).isEqualTo(365 * 24 * 60 * 60);
        assertThat(cookie.isHttpOnly()).isTrue();
    }

    @Test
    void givenANewSessionWithNordInTheCookie_whenATagWithTheThemeRenders_thenItIsNord() {
        // given
        tester.getRequest().addCookie(new Cookie("oat-theme", "nord"));

        // when
        String theme = themeRenderedBy(new OatThemeBehavior());

        // then
        assertThat(theme).isEqualTo("nord");
    }

    @Test
    void givenAThemeInTheCookieThatIsNoLongerThere_whenATagWithTheThemeRenders_thenItHasTheDefault() {
        // given
        tester.getRequest().addCookie(new Cookie("oat-theme", "no-such-theme"));

        // when
        String theme = themeRenderedBy(new OatThemeBehavior());

        // then
        assertThat(theme).isEqualTo("dark");
    }

    @Test
    void givenTheSessionStore_whenClayIsChosen_thenItIsKeptInTheSessionWithoutACookie() {
        // given
        OatSettings.get(tester.getApplication()).setThemeStore(new SessionThemeStore());
        tester.startComponentInPage(new OatThemeSwitcher("switcher"));

        // when
        tester.clickLink(CHOOSE_CLAY);

        // then
        assertThat(themeRenderedBy(new OatThemeBehavior())).isEqualTo("clay");
        assertThat(themeCookie()).isNull();
        assertThat(tester.getSession().isTemporary()).isFalse();
    }

    /** Renders a tag with the behavior and returns its data-theme. */
    private String themeRenderedBy(OatThemeBehavior behavior) {
        WebMarkupContainer container = new WebMarkupContainer("html");
        container.add(behavior);
        tester.startComponentInPage(container, Markup.of("<div wicket:id='html'></div>"));
        return tester.getTagByWicketId("html").getAttribute("data-theme");
    }

    /** The oat-theme cookie set by the last response or the redirect before it. */
    private Cookie themeCookie() {
        return Stream.concat(tester.getPreviousResponses().stream(), Stream.of(tester.getLastResponse()))
                .flatMap(response -> response.getCookies().stream())
                .filter(cookie -> cookie.getName().equals("oat-theme"))
                .reduce((first, second) -> second)
                .orElse(null);
    }
}
