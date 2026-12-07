package dev.jbaby.wicket.oat.components;

import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** OatCard: a container in Oat's card style. */
class OatCardTest {

    private final WicketTester tester = new WicketTester();

    @Test
    void givenACard_whenRendered_thenItHasOatsCardClass() {
        // given
        OatCard card = new OatCard("card");

        // when
        tester.startComponentInPage(card);

        // then
        assertThat(tester.getTagByWicketId("card").getAttribute("class")).contains("card");
    }
}
