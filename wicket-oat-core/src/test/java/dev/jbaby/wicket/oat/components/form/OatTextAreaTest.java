package dev.jbaby.wicket.oat.components.form;

import org.apache.wicket.model.Model;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** OatTextArea: a field for text over several lines. */
class OatTextAreaTest {

    private final WicketTester tester = new WicketTester();

    @Test
    void givenATextAreaWithAValue_whenRendered_thenItIsATextAreaUnderItsLabelHoldingTheValue() {
        // given
        OatTextArea<String> notes = new OatTextArea<>("id", "Label", Model.of("Value"));

        // when
        tester.startComponentInPage(notes);

        // then
        TagTester input = tester.getTagByWicketId("input");
        assertThat(tester.getTagByWicketId("label").getValue()).isEqualTo("Label");
        assertThat(input.getName()).isEqualTo("textarea");
        assertThat(input.getValue()).isEqualTo("Value");
    }
}
