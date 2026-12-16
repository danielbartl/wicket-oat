package dev.jbaby.wicket.oat.behaviors;

import dev.jbaby.wicket.oat.OatTheme;
import org.apache.wicket.markup.Markup;
import org.apache.wicket.markup.html.WebMarkupContainer;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** OatThemeBehavior: the session's current theme on any tag, such as the html tag of a page of your own. */
class OatThemeBehaviorTest {

    private final WicketTester tester = new WicketTester();

    @Test
    void givenPaperAsTheCurrentTheme_whenATagWithTheBehaviorRenders_thenItHasThePaperTheme() {
        // given
        WebMarkupContainer container = new WebMarkupContainer("id");
        container.add(new OatThemeBehavior());
        OatTheme.setCurrent(OatTheme.PAPER);

        // when
        tester.startComponentInPage(container, Markup.of("<div wicket:id=\"id\"></div>"));

        // then
        assertThat(tester.getTagByWicketId("id").getAttribute("data-theme")).isEqualTo("paper");
    }
}
