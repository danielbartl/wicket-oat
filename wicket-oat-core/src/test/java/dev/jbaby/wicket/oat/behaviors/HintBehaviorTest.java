package dev.jbaby.wicket.oat.behaviors;

import org.apache.wicket.markup.Markup;
import org.apache.wicket.markup.html.WebMarkupContainer;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** HintBehavior: any component as a hint below a field, styled by Oat. */
class HintBehaviorTest {

    private final WicketTester tester = new WicketTester();

    @Test
    void givenAHintBehavior_whenRendered_thenTheTagIsMarkedAsAnOatHint() {
        // given
        WebMarkupContainer container = new WebMarkupContainer("id");
        container.add(new HintBehavior());

        // when
        tester.startComponentInPage(container, Markup.of("<div wicket:id=\"id\"></div>"));

        // then
        assertThat(tester.getTagByWicketId("id").getAttribute("data-hint")).isNotNull();
    }
}
