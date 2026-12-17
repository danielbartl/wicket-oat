package dev.jbaby.wicket.oat;

import dev.jbaby.wicket.oat.behaviors.OatThemeBehavior;
import dev.jbaby.wicket.oat.components.OatHtml;
import dev.jbaby.wicket.oat.components.OatThemeSwitcher;
import jakarta.servlet.http.Cookie;
import org.apache.wicket.MarkupContainer;
import org.apache.wicket.markup.IMarkupResourceStreamProvider;
import org.apache.wicket.markup.Markup;
import org.apache.wicket.markup.html.WebMarkupContainer;
import org.apache.wicket.markup.html.WebPage;
import org.apache.wicket.request.resource.CssResourceReference;
import org.apache.wicket.util.resource.IResourceStream;
import org.apache.wicket.util.resource.StringResourceStream;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

/**
 * OatTheme: the colours a user sees, their choice or the application's default, stored in a long-lived cookie or in
 * the session, with the theme's stylesheet on the page. Themes of your own can be added beside the built-in ones.
 */
class OatThemeTest {

    /** Paper, the third theme of the switcher's list of built-in themes. */
    private static final String CHOOSE_PAPER = "switcher:choices:2:link";
    /** Console, the fourth. */
    private static final String CHOOSE_CONSOLE = "switcher:choices:3:link";

    private final WicketTester tester = new WicketTester();

    // --- Which theme a user sees ---

    @Test
    void givenAUserWithoutAChoice_whenATagWithTheThemeRenders_thenItHasTheDefaultTheme() {
        // given: no choice, and the default default

        // when
        String theme = themeRenderedBy(new OatThemeBehavior());

        // then
        assertThat(theme).isEqualTo("default");
    }

    @Test
    void givenHarborAsTheDefault_whenATagWithTheThemeRendersForAUserWithoutAChoice_thenItIsHarbor() {
        // given
        OatSettings.get(tester.getApplication()).setDefaultTheme(OatTheme.HARBOR);

        // when
        String theme = themeRenderedBy(new OatThemeBehavior());

        // then
        assertThat(theme).isEqualTo("harbor");
    }

    @Test
    void givenPaperChosen_whenATagPinnedToConsoleRenders_thenItIsConsole() {
        // given
        OatTheme.setCurrent(OatTheme.PAPER);

        // when
        String theme = themeRenderedBy(new OatThemeBehavior(OatTheme.CONSOLE));

        // then
        assertThat(theme).isEqualTo("console");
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
    void givenTheBuiltInThemes_whenLookedUp_thenTheyAreDefaultHarborPaperAndConsoleAndFoundByName() {
        // given
        OatSettings settings = OatSettings.get(tester.getApplication());

        // when
        OatTheme harbor = settings.findTheme("harbor");

        // then
        assertThat(harbor).isEqualTo(OatTheme.HARBOR);
        assertThat(OatTheme.builtIns()).containsExactly(OatTheme.DEFAULT, OatTheme.HARBOR, OatTheme.PAPER, OatTheme.CONSOLE);
        assertThat(settings.getThemes()).isEqualTo(OatTheme.builtIns());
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

    // --- The theme's stylesheet ---

    @Test
    void givenHarborChosen_whenAPageRenders_thenHarborsStylesheetComesAfterOatsOwn() {
        // given
        OatTheme.setCurrent(OatTheme.HARBOR);

        // when
        tester.startPage(ThemedPage.class);

        // then
        String page = tester.getLastResponseAsString();
        assertThat(page).contains("themes/harbor").contains("wicket-oat");
        assertThat(page.indexOf("themes/harbor")).isGreaterThan(page.indexOf("wicket-oat"));
    }

    @Test
    void givenTheDefaultTheme_whenAPageRenders_thenItHasNoThemeStylesheetOfItsOwn() {
        // given: Oat's own colours, which themes.css has

        // when
        tester.startPage(ThemedPage.class);

        // then
        assertThat(tester.getLastResponseAsString()).contains("data-theme=\"default\"").doesNotContain("themes/");
    }

    @Test
    void givenATagPinnedToConsole_whenItsPageRenders_thenConsolesStylesheetIsOnThePage() {
        // given: the page in the user's theme, Default

        // when
        tester.startPage(PinnedPage.class);

        // then
        assertThat(tester.getLastResponseAsString()).contains("themes/console");
    }

    @Test
    void givenAddingOatsResourcesTurnedOff_whenAPageWithATagPinnedToConsoleRenders_thenOnlyConsolesStylesheetIsAdded() {
        // given: the application adds Oat's CSS itself, where it wants it
        OatSettings.get(tester.getApplication()).setAddResources(false);

        // when
        tester.startPage(PinnedPage.class);

        // then
        assertThat(tester.getLastResponseAsString()).contains("themes/console")
                .doesNotContain("oat.min.css").doesNotContain("themes.css").doesNotContain("wicket-oat.css");
    }

    @Test
    void givenAThemeOfItsOwnWithAStylesheet_whenChosenAndAPageRenders_thenItsStylesheetIsOnThePage() {
        // given
        OatTheme brand = new OatTheme("brand", "Brand", null, new CssResourceReference(OatThemeTest.class, "brand.css"));
        OatSettings.get(tester.getApplication()).addTheme(brand);
        OatTheme.setCurrent(brand);

        // when
        tester.startPage(ThemedPage.class);

        // then
        assertThat(tester.getLastResponseAsString()).contains("brand");
    }

    // --- Storing the choice ---

    @Test
    void givenTheSwitcher_whenPaperIsChosen_thenItIsStoredInALongLivedHttpOnlyCookie() {
        // given
        tester.startComponentInPage(new OatThemeSwitcher("switcher"));

        // when
        tester.clickLink(CHOOSE_PAPER);

        // then
        Cookie cookie = cookie("oat-theme");
        assertThat(cookie.getValue()).isEqualTo("paper");
        assertThat(cookie.getMaxAge()).isEqualTo(365 * 24 * 60 * 60);
        assertThat(cookie.isHttpOnly()).isTrue();
    }

    @Test
    void givenANewSessionWithPaperInTheCookie_whenATagWithTheThemeRenders_thenItIsPaper() {
        // given
        tester.getRequest().addCookie(new Cookie("oat-theme", "paper"));

        // when
        String theme = themeRenderedBy(new OatThemeBehavior());

        // then
        assertThat(theme).isEqualTo("paper");
    }

    @Test
    void givenAThemeFromBefore080InTheCookie_whenATagWithTheThemeRenders_thenItHasTheDefault() {
        // given: Nord, one of 0.7.0's themes
        tester.getRequest().addCookie(new Cookie("oat-theme", "nord"));

        // when
        String theme = themeRenderedBy(new OatThemeBehavior());

        // then
        assertThat(theme).isEqualTo("default");
    }

    @Test
    void givenTheSessionStore_whenConsoleIsChosen_thenItIsKeptInTheSessionWithoutACookie() {
        // given
        OatSettings.get(tester.getApplication()).setThemeStore(new SessionPreferenceStore("oat-theme"));
        tester.startComponentInPage(new OatThemeSwitcher("switcher"));

        // when
        tester.clickLink(CHOOSE_CONSOLE);

        // then
        assertThat(themeRenderedBy(new OatThemeBehavior())).isEqualTo("console");
        assertThat(cookie("oat-theme")).isNull();
        assertThat(tester.getSession().isTemporary()).isFalse();
    }

    /** Renders a tag with the behavior and returns its data-theme. */
    private String themeRenderedBy(OatThemeBehavior behavior) {
        WebMarkupContainer container = new WebMarkupContainer("html");
        container.add(behavior);
        tester.startComponentInPage(container, Markup.of("<div wicket:id='html'></div>"));
        return tester.getTagByWicketId("html").getAttribute("data-theme");
    }

    /** The cookie with the name set by the last response or the redirect before it. */
    private Cookie cookie(String name) {
        return Stream.concat(tester.getPreviousResponses().stream(), Stream.of(tester.getLastResponse()))
                .flatMap(response -> response.getCookies().stream())
                .filter(cookie -> cookie.getName().equals(name))
                .reduce((first, second) -> second)
                .orElse(null);
    }

    /** A page in the user's theme with a part pinned to Console. */
    public static class PinnedPage extends ThemedPage {

        public PinnedPage() {
            add(new WebMarkupContainer("pinned").add(new OatThemeBehavior(OatTheme.CONSOLE)));
        }

        @Override
        public IResourceStream getMarkupResourceStream(MarkupContainer container, Class<?> containerClass) {
            return new StringResourceStream("<html wicket:id='html'><head></head><body><div wicket:id='pinned'></div></body></html>");
        }
    }

    /** A page of your own with Oat's html tag. */
    public static class ThemedPage extends WebPage implements IMarkupResourceStreamProvider {

        public ThemedPage() {
            add(new OatHtml("html"));
        }

        @Override
        public IResourceStream getMarkupResourceStream(MarkupContainer container, Class<?> containerClass) {
            return new StringResourceStream("<html wicket:id='html'><head></head><body></body></html>");
        }
    }
}
