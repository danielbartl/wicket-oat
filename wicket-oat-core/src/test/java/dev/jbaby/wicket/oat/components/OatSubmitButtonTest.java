package dev.jbaby.wicket.oat.components;

import dev.jbaby.wicket.oat.Oat;
import dev.jbaby.wicket.oat.OatVariant;
import dev.jbaby.wicket.oat.components.form.OatTextField;
import org.apache.wicket.markup.Markup;
import org.apache.wicket.markup.html.form.Form;
import org.apache.wicket.model.Model;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** OatSubmitButton: an Ajax submit button in Oat's style, running onSubmit for a valid form and onError for an invalid one. */
class OatSubmitButtonTest {

    private static final String FORM_WITH_A_NAME = "<form wicket:id='form'><div wicket:id='name'></div><button wicket:id='save'></button></form>";

    private final WicketTester tester = new WicketTester();
    private final List<String> calls = new ArrayList<>();
    private final Model<String> name = Model.of("");

    @Test
    void givenALabel_whenRendered_thenTheButtonShowsIt() {
        // given
        Form<Void> form = formWithARequiredName(Oat.Components.submitButton("save", "Save",
                target -> calls.add("submit"), target -> calls.add("error")));

        // when
        tester.startComponentInPage(form, Markup.of(FORM_WITH_A_NAME));

        // then
        assertThat(tester.getTagByWicketId("save").getValue()).isEqualTo("Save");
    }

    @Test
    void givenAnInvalidForm_whenSubmitted_thenOnErrorRunsAndOnSubmitDoesNot() {
        // given
        tester.startComponentInPage(formWithARequiredName(OatSubmitButton.onSubmit("save", "Save",
                target -> calls.add("submit"), target -> calls.add("error"))), Markup.of(FORM_WITH_A_NAME));
        tester.newFormTester("form").setValue("name:input", "");

        // when
        tester.executeAjaxEvent("form:save", "click");

        // then
        assertThat(calls).containsExactly("error");
    }

    @Test
    void givenAValidForm_whenSubmitted_thenOnSubmitRunsWithTheModelUpdated() {
        // given
        tester.startComponentInPage(formWithARequiredName(OatSubmitButton.onSubmit("save", "Save",
                target -> calls.add("submit with " + name.getObject()), target -> calls.add("error"))), Markup.of(FORM_WITH_A_NAME));
        tester.newFormTester("form").setValue("name:input", "Ada");

        // when
        tester.executeAjaxEvent("form:save", "click");

        // then
        assertThat(calls).containsExactly("submit with Ada");
    }

    @Test
    void givenAFormFixedAfterAFailedSubmit_whenSubmittedAgain_thenOnSubmitRuns() {
        // given
        tester.startComponentInPage(formWithARequiredName(Oat.Components.submitButton("save", "Save",
                target -> calls.add("submit"), target -> calls.add("error"))), Markup.of(FORM_WITH_A_NAME));
        tester.executeAjaxEvent("form:save", "click");
        tester.newFormTester("form").setValue("name:input", "Ada");

        // when
        tester.executeAjaxEvent("form:save", "click");

        // then
        assertThat(calls).containsExactly("error", "submit");
        assertThat(name.getObject()).isEqualTo("Ada");
    }

    @Test
    void givenAnInputTag_whenRendered_thenTheLabelIsItsValueAndTheVariantIsSet() {
        // given
        Form<Void> form = new Form<>("form");
        form.add(new OatSubmitButton("save", "Save").setVariant(OatVariant.SECONDARY));

        // when
        tester.startComponentInPage(form, Markup.of("<form wicket:id='form'><input type='submit' wicket:id='save'/></form>"));

        // then
        TagTester save = tester.getTagByWicketId("save");
        assertThat(save.getAttribute("value")).isEqualTo("Save");
        assertThat(save.getAttribute("data-variant")).isEqualTo("secondary");
    }

    private Form<Void> formWithARequiredName(OatSubmitButton save) {
        Form<Void> form = new Form<>("form");
        form.add(new OatTextField<>("name", "Name", name).setRequired(true));
        form.add(save);
        return form;
    }
}
