package dev.jbaby.wicket.oat.components.form;

import org.apache.wicket.markup.Markup;
import org.apache.wicket.markup.html.form.ChoiceRenderer;
import org.apache.wicket.markup.html.form.Form;
import org.apache.wicket.model.Model;
import org.apache.wicket.util.tester.FormTester;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** OatDropdownChoice: one of the choices, as a select. */
class OatDropdownChoiceTest {

    private final WicketTester tester = new WicketTester();

    @Test
    void givenTwoChoicesWithTheSecondChosen_whenRendered_thenTheyAreOptionsOfASelectWithTheSecondSelected() {
        // given
        OatDropdownChoice<String> choice = new OatDropdownChoice<>("id", Model.of("B"), Model.ofList(List.of("A", "B")));

        // when
        tester.startComponentInPage(choice);

        // then
        assertThat(tester.getTagByWicketId("input").getName()).isEqualTo("select");
        assertThat(tester.getLastResponseAsString()).contains(">A</option>").contains("selected=\"selected\" value=\"1\">B</option>");
    }

    @Test
    void givenAChoiceRendererOfItsOwn_whenRendered_thenItIsASelectToo() {
        // given
        OatDropdownChoice<String> choice = new OatDropdownChoice<>("id", Model.of("Select"), Model.of("A"), Model.ofList(List.of("A", "B")),
                new ChoiceRenderer<>());

        // when
        tester.startComponentInPage(choice);

        // then
        assertThat(tester.getTagByWicketId("input").getName()).isEqualTo("select");
    }

    @Test
    void givenARequiredChoice_whenRendered_thenTheLabelIsForTheSelectAndTheSelectDescribedByTheFeedbackSlot() {
        // given
        OatDropdownChoice<String> choice = requiredChoice();

        // when
        inAForm(choice);

        // then
        TagTester select = tester.getTagByWicketId("input");
        assertThat(tester.getTagByWicketId("label").getAttribute("for")).isEqualTo(select.getAttribute("id"));
        assertThat(select.getAttribute("aria-describedby")).isEqualTo(tester.getTagByWicketId("feedback").getAttribute("id"));
    }

    @Test
    void givenARequiredChoice_whenSubmittedWithoutAChoice_thenTheSelectIsInvalid() {
        // given
        FormTester form = inAForm(requiredChoice());

        // when
        form.submit();

        // then
        assertThat(tester.getTagByWicketId("input").getAttribute("aria-invalid")).isEqualTo("true");
    }

    private static OatDropdownChoice<String> requiredChoice() {
        OatDropdownChoice<String> choice = new OatDropdownChoice<>("choice", "Choice", Model.of((String) null), Model.ofList(List.of("A", "B")));
        choice.setRequired(true);
        return choice;
    }

    private FormTester inAForm(OatDropdownChoice<String> choice) {
        Form<Void> form = new Form<>("form");
        form.add(choice);
        tester.startComponentInPage(form, Markup.of("<form wicket:id='form'><div wicket:id='choice'></div></form>"));
        return tester.newFormTester("form");
    }
}
