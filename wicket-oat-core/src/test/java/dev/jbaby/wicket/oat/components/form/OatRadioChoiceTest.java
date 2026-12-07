package dev.jbaby.wicket.oat.components.form;

import org.apache.wicket.model.Model;
import org.apache.wicket.util.tester.FormTester;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;

import static dev.jbaby.wicket.oat.components.form.ChoiceFields.SIZES;
import static dev.jbaby.wicket.oat.components.form.ChoiceFields.inAForm;
import static org.assertj.core.api.Assertions.assertThat;

/** OatRadioChoice: one of a few choices, as radio buttons under a legend, stacked or in a row. */
class OatRadioChoiceTest {

    private final WicketTester tester = new WicketTester();

    @Test
    void givenARequiredSizeChoice_whenRendered_thenItIsARequiredFieldsetWithALegend() {
        // given
        OatRadioChoice<String> size = new OatRadioChoice<>("choice", "Size", Model.of("Medium"), SIZES).setRequired(true);

        // when
        inAForm(tester, size);

        // then
        TagTester container = tester.getTagByWicketId("container");
        assertThat(container.getName()).isEqualTo("fieldset");
        assertThat(container.getAttribute("data-required")).isEmpty();
        TagTester legend = tester.getTagByWicketId("label");
        assertThat(legend.getName()).isEqualTo("legend");
        assertThat(legend.getAttribute("for")).isNull();
    }

    @Test
    void givenARequiredSizeChoice_whenRendered_thenTheRadioButtonsAreARequiredStackedRadioGroup() {
        // given
        OatRadioChoice<String> size = new OatRadioChoice<>("choice", "Size", Model.of("Medium"), SIZES).setRequired(true);

        // when
        inAForm(tester, size);

        // then
        TagTester group = tester.getTagByWicketId("input");
        assertThat(group.getAttribute("role")).isEqualTo("radiogroup");
        assertThat(group.getAttribute("class")).isEqualTo("vstack gap-2");
        assertThat(group.getAttribute("aria-required")).isEqualTo("true");
    }

    @Test
    void givenMediumChosen_whenRendered_thenEachRadioButtonIsInItsLabelAsOatStylesItWithMediumChecked() {
        // given
        OatRadioChoice<String> size = new OatRadioChoice<>("choice", "Size", Model.of("Medium"), SIZES);

        // when
        inAForm(tester, size);

        // then
        String group = tester.getTagByWicketId("input").getValue();
        assertThat(group).contains("<label><input name=\"choice:input\" type=\"radio\"");
        assertThat(group).containsPattern("checked=\"checked\"[^>]*/> Medium</label>");
    }

    @Test
    void givenAnInlineChoice_whenRendered_thenTheRadioButtonsAreInARow() {
        // given
        OatRadioChoice<String> size = new OatRadioChoice<>("choice", Model.of("Size"), Model.of((String) null), SIZES).setInline(true);

        // when
        inAForm(tester, size);

        // then
        assertThat(tester.getTagByWicketId("input").getAttribute("class")).isEqualTo("hstack");
    }

    @Test
    void givenNoSize_whenLargeIsChosenAndSubmitted_thenTheSizeIsLarge() {
        // given
        Model<String> size = Model.of((String) null);
        FormTester form = inAForm(tester, new OatRadioChoice<>("choice", Model.of("Size"), size, SIZES).setInline(true));
        form.select("choice:input", 2);

        // when
        form.submit();

        // then
        assertThat(size.getObject()).isEqualTo("Large");
    }
}
