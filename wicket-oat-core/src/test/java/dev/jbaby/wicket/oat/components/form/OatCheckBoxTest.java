package dev.jbaby.wicket.oat.components.form;

import org.apache.wicket.model.Model;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** OatCheckBox: a check box inside its label, with a feedback slot for a hint or an error below. */
class OatCheckBoxTest {

    private final WicketTester tester = new WicketTester();

    @Test
    void givenACheckedCheckBox_whenRendered_thenItShowsItsLabelAndIsChecked() {
        // given
        OatCheckBox agree = new OatCheckBox("id", "Label", Model.of(true));

        // when
        tester.startComponentInPage(agree);

        // then
        assertThat(tester.getTagByWicketId("label").getValue()).isEqualTo("Label");
        assertThat(tester.getTagByWicketId("input").getAttribute("checked")).isEqualTo("checked");
    }

    @Test
    void givenAHint_whenRendered_thenItShowsInTheFeedbackSlot() {
        // given
        OatCheckBox agree = new OatCheckBox("id", Model.of("Label"), Model.of(true), Model.of("Helper text"));

        // when
        tester.startComponentInPage(agree);

        // then
        assertThat(tester.getTagByWicketId("feedback").getValue()).isEqualTo("Helper text");
    }

    @Test
    void givenACheckBox_whenRendered_thenItsTextIsASpanInTheLabelWrappingTheInputSoTheLabelNeedsNoFor() {
        // given
        OatCheckBox agree = new OatCheckBox("id", "I agree", Model.of(false));

        // when
        tester.startComponentInPage(agree);

        // then
        TagTester text = tester.getTagByWicketId("label");
        assertThat(text.getName()).isEqualTo("span");
        assertThat(text.getAttribute("for")).isNull();
    }

    @Test
    void givenACheckBox_whenRendered_thenTheFeedbackSlotIsOutsideTheLabelInADivSoTheHtmlIsValid() {
        // given
        OatCheckBox agree = new OatCheckBox("id", "I agree", Model.of(false));

        // when
        tester.startComponentInPage(agree);

        // then
        TagTester container = tester.getTagByWicketId("container");
        assertThat(container.getName()).isEqualTo("div");
        assertThat(container.getChild("label").getValue()).doesNotContain("role=\"status\"");
    }
}
