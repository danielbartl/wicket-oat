package dev.jbaby.wicket.oat.components;

import dev.jbaby.wicket.oat.behaviors.SpinnerBehavior;
import org.apache.wicket.model.Model;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** OatSpinner: Oat's busy indicator. */
class OatSpinnerTest {

    private final WicketTester tester = new WicketTester();

    @Test
    void givenASpinner_whenRendered_thenItTellsScreenReadersItIsBusy() {
        // given
        OatSpinner spinner = new OatSpinner("spinner");

        // when
        tester.startComponentInPage(spinner);

        // then
        assertThat(tester.getTagByWicketId("spinner").getAttribute("aria-busy")).isEqualTo("true");
    }

    @Test
    void givenALargeSize_whenRendered_thenTheSpinnerIsLarge() {
        // given
        OatSpinner spinner = new OatSpinner("spinner", Model.of(SpinnerBehavior.Size.LARGE));

        // when
        tester.startComponentInPage(spinner);

        // then
        assertThat(tester.getTagByWicketId("spinner").getAttribute("data-spinner")).isEqualTo("large");
    }
}
