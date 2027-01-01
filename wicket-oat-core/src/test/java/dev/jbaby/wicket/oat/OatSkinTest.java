package dev.jbaby.wicket.oat;

import dev.jbaby.wicket.oat.behaviors.OatSkinBehavior;
import dev.jbaby.wicket.oat.components.OatHtml;
import dev.jbaby.wicket.oat.components.OatSkinSwitcher;
import jakarta.servlet.http.Cookie;
import org.apache.wicket.MarkupContainer;
import org.apache.wicket.markup.IMarkupResourceStreamProvider;
import org.apache.wicket.markup.Markup;
import org.apache.wicket.markup.html.WebMarkupContainer;
import org.apache.wicket.markup.html.WebPage;
import org.apache.wicket.util.resource.IResourceStream;
import org.apache.wicket.util.resource.StringResourceStream;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

/**
 * OatSkin: the shapes a user sees, their choice or the application's default (Oat's own look), stored in a
 * long-lived cookie, with the skin's stylesheets on the page.
 */
class OatSkinTest {

    /** Lyra, the third of the switcher's skins. */
    private static final String CHOOSE_LYRA = "switcher:choices:2:link";

    private final WicketTester tester = new WicketTester();

    @Test
    void givenAUserWithoutAChoice_whenAPageRenders_thenItHasOatsOwnLookAndNoSkinStylesheet() {
        // given: no choice, and the default default

        // when
        tester.startPage(SkinnedPage.class);

        // then
        String page = tester.getLastResponseAsString();
        assertThat(TagTester.createTagByName(page, "html").getAttribute("data-skin")).isEqualTo("oat");
        assertThat(page).doesNotContain("skins/");
    }

    @Test
    void givenVegaAsTheDefault_whenAPageRendersForAUserWithoutAChoice_thenItIsVega() {
        // given
        OatSettings.get(tester.getApplication()).setDefaultSkin(OatSkin.VEGA);

        // when
        String skin = skinRenderedBy(new OatSkinBehavior());

        // then
        assertThat(skin).isEqualTo("vega");
    }

    @Test
    void givenSketchChosen_whenAPageRenders_thenTheSharedSkinRulesComeBeforeSketchsAndBothAfterOatsOwn() {
        // given
        OatSkin.setCurrent(OatSkin.SKETCH);

        // when
        tester.startPage(SkinnedPage.class);

        // then
        String page = tester.getLastResponseAsString();
        assertThat(page).contains("wicket-oat").contains("skins/skin").contains("skins/sketch");
        assertThat(page.indexOf("wicket-oat")).isLessThan(page.indexOf("skins/skin"));
        assertThat(page.indexOf("skins/skin")).isLessThan(page.indexOf("skins/sketch"));
    }

    @Test
    void givenTheBuiltInSkins_whenListed_thenOatComesFirstFollowedByShadcnsNineStyles() {
        // given
        OatSettings settings = OatSettings.get(tester.getApplication());

        // when
        List<String> skins = settings.getSkins().stream().map(OatSkin::value).toList();

        // then
        assertThat(skins).containsExactly("oat", "vega", "lyra", "nova", "maia", "mira", "luma", "rhea", "sera", "sketch", "siva");
        assertThat(settings.findSkin("sera")).isEqualTo(OatSkin.SERA);
        assertThat(OatSkin.builtIns()).allSatisfy(skin -> assertThat(skin.stylesheet() == null).isEqualTo(skin == OatSkin.OAT));
    }

    @Test
    void givenANameThatIsNotLowerCaseLettersDigitsAndDashes_whenASkinIsMadeOfIt_thenItIsRejected() {
        // given: a name that would be unsafe as an attribute's value

        // when
        Throwable thrown = catchThrowable(() -> new OatSkin("x\" onclick=\"y", "X", null));

        // then
        assertThat(thrown).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void givenTheSwitcherWithOatCurrent_whenRendered_thenEachSkinIsALinkNamedByItsLabelAndOatIsMarked() {
        // given: no choice

        // when
        tester.startComponentInPage(new OatSkinSwitcher("switcher"));

        // then
        List<TagTester> links = TagTester.createTagsByAttribute(tester.getLastResponseAsString(), "wicket:id", "link", false);
        assertThat(links).extracting(link -> link.getAttribute("aria-label"))
                .containsExactly("Oat", "Vega", "Lyra", "Nova", "Maia", "Mira", "Luma", "Rhea", "Sera", "Sketch", "Siva");
        assertThat(links.getFirst().getAttribute("aria-current")).isEqualTo("true");
        assertThat(links.get(1).getAttribute("aria-current")).isNull();
    }

    @Test
    void givenTheSwitcher_whenLyraIsChosen_thenItIsStoredInALongLivedHttpOnlyCookieOfItsOwn() {
        // given
        tester.startComponentInPage(new OatSkinSwitcher("switcher"));

        // when
        tester.clickLink(CHOOSE_LYRA);

        // then
        Cookie cookie = cookie("oat-skin");
        assertThat(cookie.getValue()).isEqualTo("lyra");
        assertThat(cookie.getMaxAge()).isEqualTo(365 * 24 * 60 * 60);
        assertThat(cookie.isHttpOnly()).isTrue();
    }

    @Test
    void givenANewSessionWithLyraInTheCookie_whenAPageRenders_thenItIsLyra() {
        // given
        tester.getRequest().addCookie(new Cookie("oat-skin", "lyra"));

        // when
        String skin = skinRenderedBy(new OatSkinBehavior());

        // then
        assertThat(skin).isEqualTo("lyra");
    }

    @Test
    void givenAnUnknownSkinInTheCookie_whenAPageRenders_thenItHasTheDefault() {
        // given
        tester.getRequest().addCookie(new Cookie("oat-skin", "no-such-skin"));

        // when
        String skin = skinRenderedBy(new OatSkinBehavior());

        // then
        assertThat(skin).isEqualTo("oat");
    }

    /** Renders a tag with the behavior and returns its data-skin. */
    private String skinRenderedBy(OatSkinBehavior behavior) {
        WebMarkupContainer container = new WebMarkupContainer("html");
        container.add(behavior);
        tester.startComponentInPage(container, Markup.of("<div wicket:id='html'></div>"));
        return tester.getTagByWicketId("html").getAttribute("data-skin");
    }

    /** The cookie with the name set by the last response or the redirect before it. */
    private Cookie cookie(String name) {
        return Stream.concat(tester.getPreviousResponses().stream(), Stream.of(tester.getLastResponse()))
                .flatMap(response -> response.getCookies().stream())
                .filter(cookie -> cookie.getName().equals(name))
                .reduce((first, second) -> second)
                .orElse(null);
    }

    /** A page of your own with Oat's html tag. */
    public static class SkinnedPage extends WebPage implements IMarkupResourceStreamProvider {

        public SkinnedPage() {
            add(new OatHtml("html"));
        }

        @Override
        public IResourceStream getMarkupResourceStream(MarkupContainer container, Class<?> containerClass) {
            return new StringResourceStream("<html wicket:id='html'><head></head><body></body></html>");
        }
    }
}
