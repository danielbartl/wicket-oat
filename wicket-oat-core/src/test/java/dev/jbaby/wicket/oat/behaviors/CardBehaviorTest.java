package dev.jbaby.wicket.oat.behaviors;

import org.apache.wicket.markup.html.WebMarkupContainer;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** CardBehavior: any container as an Oat card. */
class CardBehaviorTest {

    private final WicketTester tester = new WicketTester();

    @Test
    void givenACard_whenRendered_thenTheTagHasTheCardClass() {
        // given
        WebMarkupContainer container = new WebMarkupContainer("id");
        container.add(new CardBehavior());

        // when
        tester.startComponentInPage(container);

        // then
        assertThat(tester.getTagByWicketId("id").getAttribute("class")).contains("card");
    }
}
