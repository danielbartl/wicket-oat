package dev.jbaby.wicket.oat.components;

import dev.jbaby.wicket.oat.OatSettings;
import dev.jbaby.wicket.oat.OatTheme;
import org.apache.wicket.MarkupContainer;
import org.apache.wicket.markup.IMarkupResourceStreamProvider;
import org.apache.wicket.markup.html.WebPage;
import org.apache.wicket.util.resource.IResourceStream;
import org.apache.wicket.util.resource.StringResourceStream;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** OatThemeSwitcher: a link for each theme, the current one marked; choosing one shows the page in it. */
class OatThemeSwitcherTest {

    private final WicketTester tester = new WicketTester();

    @Test
    void givenDefaultHarborAndAThemeOfItsOwnWithHarborCurrent_whenRendered_thenEachIsALinkNamedByItsLabelAndHarborIsMarked() {
        // given
        defaultHarborAndBrand();
        OatTheme.setCurrent(OatTheme.HARBOR);

        // when
        tester.startComponentInPage(new OatThemeSwitcher("switcher"));

        // then
        List<TagTester> links = TagTester.createTagsByAttribute(tester.getLastResponseAsString(), "wicket:id", "link", false);
        assertThat(links).extracting(link -> link.getAttribute("title")).containsExactly("Default", "Harbor", "Brand");
        assertThat(links).extracting(link -> link.getAttribute("aria-current")).containsExactly(null, "true", null);
    }

    @Test
    void givenAThemeWithoutAnIcon_whenRendered_thenItsLinkShowsItsLabel() {
        // given
        defaultHarborAndBrand();

        // when
        tester.startComponentInPage(new OatThemeSwitcher("switcher"));

        // then
        assertThat(tester.getLastResponseAsString()).contains(">Brand</span>");
    }

    @Test
    void givenHarborCurrent_whenDefaultIsChosen_thenThePageIsShownInDefault() {
        // given
        defaultHarborAndBrand();
        OatTheme.setCurrent(OatTheme.HARBOR);
        tester.startPage(SwitcherPage.class);

        // when
        tester.clickLink("switcher:choices:0:link");

        // then
        assertThat(TagTester.createTagByName(tester.getLastResponseAsString(), "html").getAttribute("data-theme")).isEqualTo("default");
    }

    @Test
    void givenAPageWithNothingStatefulButTheSwitcher_whenRendered_thenThePageIsStateless() {
        // given
        SwitcherPage page = new SwitcherPage();

        // when
        tester.startPage(page);

        // then
        assertThat(page.isPageStateless()).isTrue();
    }

    @Test
    void givenAStatelessPageWithTheSwitcher_whenConsoleIsChosen_thenThePageIsShownInConsole() {
        // given: Console, the fourth of the built-in themes
        tester.startPage(SwitcherPage.class);

        // when
        tester.clickLink("switcher:choices:3:link");

        // then
        assertThat(TagTester.createTagByName(tester.getLastResponseAsString(), "html").getAttribute("data-theme")).isEqualTo("console");
    }

    private void defaultHarborAndBrand() {
        OatSettings.get(tester.getApplication()).setThemes(List.of(OatTheme.DEFAULT, OatTheme.HARBOR)).addTheme(new OatTheme("brand", "Brand"));
    }

    /** A page with nothing stateful but the theme switcher. */
    public static class SwitcherPage extends WebPage implements IMarkupResourceStreamProvider {

        public SwitcherPage() {
            add(new OatHtml("html"));
            add(new OatThemeSwitcher("switcher"));
        }

        @Override
        public IResourceStream getMarkupResourceStream(MarkupContainer container, Class<?> containerClass) {
            return new StringResourceStream("<html wicket:id='html'><body><div wicket:id='switcher'></div></body></html>");
        }
    }
}
