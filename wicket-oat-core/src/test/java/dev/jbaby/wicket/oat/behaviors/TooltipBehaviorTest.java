package dev.jbaby.wicket.oat.behaviors;

import org.apache.wicket.markup.html.WebMarkupContainer;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** TooltipBehavior: a text shown as Oat's tooltip on any component, above it or where you place it. */
class TooltipBehaviorTest {

    private final WicketTester tester = new WicketTester();

    @Test
    void givenATooltip_whenRendered_thenTheTagHasItAsItsTitleInTheDefaultPlace() {
        // given
        WebMarkupContainer container = new WebMarkupContainer("id");
        container.add(new TooltipBehavior("Helpful text"));

        // when
        tester.startComponentInPage(container);

        // then
        TagTester tag = tester.getTagByWicketId("id");
        assertThat(tag.getAttribute("title")).isEqualTo("Helpful text");
        assertThat(tag.getAttribute("data-tooltip-placement")).isNull();
    }

    @Test
    void givenATooltipPlacedBelow_whenRendered_thenTheTagSaysSo() {
        // given
        WebMarkupContainer container = new WebMarkupContainer("id");
        container.add(new TooltipBehavior("Helpful text").setPlacement(TooltipBehavior.Placement.BOTTOM));

        // when
        tester.startComponentInPage(container);

        // then
        assertThat(tester.getTagByWicketId("id").getAttribute("data-tooltip-placement")).isEqualTo("bottom");
    }
}
