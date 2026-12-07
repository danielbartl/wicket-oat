package dev.jbaby.wicket.oat.components;

import org.apache.wicket.model.Model;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** OatEmptyState: a title and a message shown where there is nothing to list yet. */
class OatEmptyStateTest {

    private final WicketTester tester = new WicketTester();

    @Test
    void givenATitleAndAMessage_whenRendered_thenItShowsBoth() {
        // given
        OatEmptyState empty = new OatEmptyState("empty", Model.of("No Data"), Model.of("Please add some."));

        // when
        tester.startComponentInPage(empty);

        // then
        assertThat(tester.getTagByWicketId("title").getValue()).isEqualTo("No Data");
        assertThat(tester.getTagByWicketId("message").getValue()).isEqualTo("Please add some.");
    }
}
