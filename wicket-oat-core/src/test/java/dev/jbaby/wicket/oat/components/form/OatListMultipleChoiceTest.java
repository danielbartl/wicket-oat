package dev.jbaby.wicket.oat.components.form;

import org.apache.wicket.model.IModel;
import org.apache.wicket.model.Model;
import org.apache.wicket.util.tester.FormTester;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static dev.jbaby.wicket.oat.components.form.ChoiceFields.SIZES;
import static dev.jbaby.wicket.oat.components.form.ChoiceFields.inAForm;
import static org.assertj.core.api.Assertions.assertThat;

/** OatListMultipleChoice: any of the choices, as a select that allows several. */
class OatListMultipleChoiceTest {

    private final WicketTester tester = new WicketTester();

    @Test
    void givenASizesChoiceOfThreeRows_whenRendered_thenItIsALabelledMultipleSelectThreeRowsHigh() {
        // given
        OatListMultipleChoice<String> sizes = new OatListMultipleChoice<>("choice", "Sizes", Model.ofList(new ArrayList<>()), SIZES).setMaxRows(3);

        // when
        inAForm(tester, sizes);

        // then
        TagTester select = tester.getTagByWicketId("input");
        assertThat(select.getName()).isEqualTo("select");
        assertThat(select.getAttribute("multiple")).isEqualTo("multiple");
        assertThat(select.getAttribute("size")).isEqualTo("3");
        assertThat(tester.getTagByWicketId("label").getAttribute("for")).isEqualTo(select.getAttribute("id"));
    }

    @Test
    void givenNoSizes_whenSmallAndLargeAreSelectedAndSubmitted_thenTheSizesAreSmallAndLarge() {
        // given
        IModel<List<String>> sizes = Model.ofList(new ArrayList<>());
        FormTester form = inAForm(tester, new OatListMultipleChoice<>("choice", "Sizes", sizes, SIZES).setMaxRows(3));
        form.selectMultiple("choice:input", new int[] {0, 2}, true);

        // when
        form.submit();

        // then
        assertThat(sizes.getObject()).containsExactly("Small", "Large");
    }
}
