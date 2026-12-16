package dev.jbaby.wicket.oat;

import dev.jbaby.wicket.oat.behaviors.OatDensityBehavior;
import org.apache.wicket.markup.Markup;
import org.apache.wicket.markup.html.WebMarkupContainer;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

/**
 * OatDensity: how much space Oat leaves around things, default or compact, set for the application in OatSettings
 * and put on the html tag by the layouts; OatDensityBehavior puts it on any tag, or pins a part to a density.
 */
class OatDensityTest {

    private final WicketTester tester = new WicketTester();

    @Test
    void givenTheDefaultDensity_whenATagWithTheBehaviorRenders_thenItHasNoDensityAttribute() {
        // given: no density set, so the default

        // when
        String density = densityRenderedBy(new OatDensityBehavior());

        // then
        assertThat(density).isNull();
    }

    @Test
    void givenACompactApplication_whenATagWithTheBehaviorRenders_thenItIsCompact() {
        // given
        OatSettings.get(tester.getApplication()).setDensity(OatDensity.COMPACT);

        // when
        String density = densityRenderedBy(new OatDensityBehavior());

        // then
        assertThat(density).isEqualTo("compact");
    }

    @Test
    void givenADefaultApplication_whenATagPinnedToCompactRenders_thenItIsCompact() {
        // given: no density set, so the default

        // when
        String density = densityRenderedBy(new OatDensityBehavior(OatDensity.COMPACT));

        // then
        assertThat(density).isEqualTo("compact");
    }

    @Test
    void givenACompactApplication_whenATagPinnedToTheDefaultRenders_thenItSaysDefault() {
        // given
        OatSettings.get(tester.getApplication()).setDensity(OatDensity.COMPACT);

        // when
        String density = densityRenderedBy(new OatDensityBehavior(OatDensity.DEFAULT));

        // then
        assertThat(density).isEqualTo("default");
    }

    @Test
    void givenTheSettings_whenNoDensityIsSet_thenItIsRejected() {
        // given
        OatSettings settings = OatSettings.get(tester.getApplication());

        // when
        Throwable thrown = catchThrowable(() -> settings.setDensity(null));

        // then
        assertThat(thrown).isInstanceOf(NullPointerException.class);
    }

    @Test
    void givenACompactApplication_whenAnAppLayoutPageRenders_thenItsHtmlTagIsCompactBesideItsTheme() {
        // given
        OatSettings.get(tester.getApplication()).setDensity(OatDensity.COMPACT);

        // when
        tester.startPage(LayoutTestPage.class);

        // then
        TagTester html = TagTester.createTagByName(tester.getLastResponseAsString(), "html");
        assertThat(html.getAttribute("data-density")).isEqualTo("compact");
        assertThat(html.getAttribute("data-theme")).isEqualTo("default");
    }

    /** Renders a tag with the behavior and returns its data-density. */
    private String densityRenderedBy(OatDensityBehavior behavior) {
        WebMarkupContainer container = new WebMarkupContainer("html");
        container.add(behavior);
        tester.startComponentInPage(container, Markup.of("<div wicket:id='html'></div>"));
        return tester.getTagByWicketId("html").getAttribute("data-density");
    }
}
