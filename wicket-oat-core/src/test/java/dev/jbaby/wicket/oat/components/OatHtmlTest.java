package dev.jbaby.wicket.oat.components;

import dev.jbaby.wicket.oat.OatDensity;
import dev.jbaby.wicket.oat.OatSettings;
import dev.jbaby.wicket.oat.OatMode;
import dev.jbaby.wicket.oat.OatTheme;
import org.apache.wicket.MarkupContainer;
import org.apache.wicket.markup.IMarkupResourceStreamProvider;
import org.apache.wicket.markup.html.WebPage;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.util.resource.IResourceStream;
import org.apache.wicket.util.resource.StringResourceStream;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;

import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;

/** OatHtml: the html tag of a base page of your own, given the theme, mode, density and language Oat layouts have. */
class OatHtmlTest {

    private final WicketTester tester = new WicketTester();

    @Test
    void givenTheHarborThemeDarkModeCompactDensityAndAGermanUser_whenAnOwnBasePageRenders_thenItsHtmlTagHasThem() {
        // given
        OatSettings.get(tester.getApplication()).setDefaultTheme(OatTheme.HARBOR).setDefaultMode(OatMode.DARK).setDensity(OatDensity.COMPACT);
        tester.getSession().setLocale(Locale.GERMANY);

        // when
        tester.startPage(OwnBasePage.class);

        // then
        TagTester html = TagTester.createTagByName(tester.getLastResponseAsString(), "html");
        assertThat(html.getAttribute("data-theme")).isEqualTo("harbor");
        assertThat(html.getAttribute("data-mode")).isEqualTo("dark");
        assertThat(html.getAttribute("data-density")).isEqualTo("compact");
        assertThat(html.getAttribute("lang")).isEqualTo("de-DE");
    }

    @Test
    void givenAComponentInsideTheHtmlTag_whenThePageRenders_thenItRendersAsThoughItWereThePagesOwn() {
        // given: the html tag is transparent, so the page's components can sit anywhere inside it
        OwnBasePage page = new OwnBasePage();

        // when
        tester.startPage(page);

        // then
        assertThat(tester.getTagByWicketId("greeting").getValue()).isEqualTo("Hello");
    }

    /** A base page of an app's own, not an Oat layout. */
    public static class OwnBasePage extends WebPage implements IMarkupResourceStreamProvider {

        public OwnBasePage() {
            add(new OatHtml("html"));
            add(new Label("greeting", "Hello"));
        }

        @Override
        public IResourceStream getMarkupResourceStream(MarkupContainer container, Class<?> containerClass) {
            return new StringResourceStream("<html wicket:id='html'><body><p wicket:id='greeting'></p></body></html>");
        }
    }
}
