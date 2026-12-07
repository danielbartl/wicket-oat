package dev.jbaby.wicket.oat.components;

import org.apache.wicket.markup.Markup;
import org.apache.wicket.model.Model;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** OatProgress: a native progress bar. */
class OatProgressTest {

    private static final String PROGRESS = "<progress wicket:id='progress'></progress>";

    private final WicketTester tester = new WicketTester();

    @Test
    void givenAValue_whenRendered_thenItIsAProgressElementWithThatValue() {
        // given
        OatProgress progress = new OatProgress("progress", 50);

        // when
        tester.startComponentInPage(progress, Markup.of(PROGRESS));

        // then
        TagTester tag = tester.getTagByWicketId("progress");
        assertThat(tag.getName()).isEqualTo("progress");
        assertThat(tag.getAttribute("value")).isEqualTo("50");
    }

    @Test
    void givenAValueAndAMaximum_whenRendered_thenItHasBoth() {
        // given
        OatProgress progress = new OatProgress("progress", Model.of(50), Model.of(200));

        // when
        tester.startComponentInPage(progress, Markup.of(PROGRESS));

        // then
        TagTester tag = tester.getTagByWicketId("progress");
        assertThat(tag.getAttribute("value")).isEqualTo("50");
        assertThat(tag.getAttribute("max")).isEqualTo("200");
    }
}
