package dev.jbaby.wicket.oat.behaviors;

import org.apache.wicket.markup.Markup;
import org.apache.wicket.markup.html.WebMarkupContainer;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** FieldBehavior: any component as a field container, styled by Oat. */
class FieldBehaviorTest {

    private final WicketTester tester = new WicketTester();

    @Test
    void givenAFieldBehavior_whenRendered_thenTheTagIsMarkedAsAnOatField() {
        // given
        WebMarkupContainer container = new WebMarkupContainer("id");
        container.add(new FieldBehavior());

        // when
        tester.startComponentInPage(container, Markup.of("<div wicket:id=\"id\"></div>"));

        // then
        assertThat(tester.getTagByWicketId("id").getAttribute("data-field")).isNotNull();
    }
}
