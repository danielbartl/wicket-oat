package dev.jbaby.wicket.oat.components.form;

import org.apache.wicket.model.IModel;
import org.apache.wicket.model.Model;
import org.apache.wicket.util.tester.FormTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static dev.jbaby.wicket.oat.components.form.ChoiceFields.SIZES;
import static dev.jbaby.wicket.oat.components.form.ChoiceFields.inAForm;
import static org.assertj.core.api.Assertions.assertThat;

/** OatCheckBoxMultipleChoice: any of a few choices, as a group of check boxes. */
class OatCheckBoxMultipleChoiceTest {

    private final WicketTester tester = new WicketTester();

    @Test
    void givenASizesChoice_whenRendered_thenTheCheckBoxesAreAGroup() {
        // given
        OatCheckBoxMultipleChoice<String> sizes = new OatCheckBoxMultipleChoice<>("choice", "Sizes", Model.ofList(new ArrayList<>()), SIZES);

        // when
        inAForm(tester, sizes);

        // then
        assertThat(tester.getTagByWicketId("input").getAttribute("role")).isEqualTo("group");
    }

    @Test
    void givenSmallChosen_whenMediumAndLargeAreChosenInsteadAndSubmitted_thenTheSameListHoldsThem() {
        // given
        List<String> chosen = new ArrayList<>(List.of("Small"));
        IModel<List<String>> sizes = Model.ofList(chosen);
        FormTester form = inAForm(tester, new OatCheckBoxMultipleChoice<>("choice", "Sizes", sizes, SIZES));
        form.selectMultiple("choice:input", new int[] {1, 2}, true);

        // when
        form.submit();

        // then
        assertThat(chosen).containsExactly("Medium", "Large");
        assertThat(tester.getTagByWicketId("feedback").getValue()).isBlank();
    }

    @Test
    void givenARequiredSizesChoice_whenSubmittedWithNoneChosen_thenTheFieldSaysItIsRequired() {
        // given
        FormTester form = inAForm(tester, new OatCheckBoxMultipleChoice<>("choice", "Sizes", Model.ofList(new ArrayList<>()), SIZES).setRequired(true));

        // when
        form.submit();

        // then
        assertThat(tester.getTagByWicketId("feedback").getValue()).isEqualTo("&#039;Sizes&#039; is required.");
    }
}
