package dev.jbaby.wicket.oat.components.form;

import org.apache.wicket.markup.Markup;
import org.apache.wicket.markup.html.form.Form;
import org.apache.wicket.model.CompoundPropertyModel;
import org.apache.wicket.model.IModel;
import org.apache.wicket.model.Model;
import org.apache.wicket.util.tester.FormTester;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * OatTagInput: a box the user types tags into, kept as a list. The tags travel as a comma-separated value in a
 * hidden input, which a script keeps in step with Oat's tag input.
 */
class OatTagInputTest {

    private static final String FORM_WITH_TAGS = "<form wicket:id='form'><div wicket:id='tags'></div></form>";

    private final WicketTester tester = new WicketTester();

    @Test
    void givenTwoTags_whenRendered_thenTheyAreTheHiddenInputsValueBesideOatsTagInput() {
        // given
        OatTagInput tags = new OatTagInput("tags", "Tags", Model.ofList(List.of("apple", "mango")));

        // when
        tester.startComponentInPage(tags);

        // then
        TagTester input = tester.getTagByWicketId("input");
        assertThat(input.getAttribute("type")).isEqualTo("hidden");
        assertThat(input.getAttribute("value")).isEqualTo("apple,mango");
        assertThat(tester.getTagByWicketId("taginput").getName()).isEqualTo("ot-taginput");
    }

    @Test
    void givenATagInput_whenRendered_thenAScriptKeepsTheHiddenInputInStepWithOatsTagInput() {
        // given
        OatTagInput tags = new OatTagInput("tags", "Tags", Model.ofList(List.of("apple")));

        // when
        tester.startComponentInPage(tags);

        // then
        assertThat(tester.getLastResponseAsString())
                .contains(tester.getTagByWicketId("input").getAttribute("id"))
                .contains(tester.getTagByWicketId("taginput").getAttribute("id"));
    }

    @Test
    void givenNoPlaceholder_whenRendered_thenTheTextBoxsPlaceholderComesFromTheResources() {
        // given
        OatTagInput tags = new OatTagInput("tags", "Tags", Model.ofList(new ArrayList<>()));

        // when
        tester.startComponentInPage(tags);

        // then
        assertThat(tester.getTagByWicketId("text").getAttribute("placeholder")).isEqualTo("Add tags...");
    }

    @Test
    void givenAPlaceholder_whenRendered_thenItIsTheTextBoxsNotTheHiddenInputs() {
        // given
        OatTagInput tags = new OatTagInput("tags", "Tags", Model.ofList(new ArrayList<>())).setPlaceholder("Add a topic");

        // when
        startInAForm(tags);

        // then
        assertThat(tester.getTagByWicketId("text").getAttribute("placeholder")).isEqualTo("Add a topic");
        assertThat(tester.getTagByWicketId("input").getAttribute("placeholder")).isNull();
    }

    @Test
    void givenTagsWithSpacesBlanksAndADuplicate_whenSubmitted_thenTheListHasEachTagOnceTrimmed() {
        // given
        IModel<List<String>> tags = Model.ofList(new ArrayList<>());
        FormTester form = startInAForm(new OatTagInput("tags", "Tags", tags));
        form.setValue("tags:input", " apple, mango,,apple ,kiwi");

        // when
        form.submit();

        // then
        tester.assertNoErrorMessage();
        assertThat(tags.getObject()).containsExactly("apple", "mango", "kiwi");
    }

    @Test
    void givenAnOptionalTagInput_whenSubmittedWithoutTags_thenTheListIsEmpty() {
        // given
        IModel<List<String>> tags = Model.ofList(new ArrayList<>(List.of("old")));
        FormTester form = startInAForm(new OatTagInput("tags", "Tags", tags));
        form.setValue("tags:input", "");

        // when
        form.submit();

        // then
        assertThat(tags.getObject()).isEmpty();
    }

    @Test
    void givenARequiredTagInput_whenSubmittedWithoutTags_thenItIsRequired() {
        // given
        FormTester form = startInAForm(new OatTagInput("tags", "Tags", Model.ofList(new ArrayList<>(List.of("old")))).setRequired(true));
        form.setValue("tags:input", "");

        // when
        form.submit();

        // then
        tester.assertErrorMessages("'Tags' is required.");
    }

    @Test
    void givenARequiredTagInputWithAHint_whenRendered_thenTheLabelHintAndRequiredBelongToTheBoxTheUserTypesIn() {
        // given
        OatTagInput tags = new OatTagInput("tags", Model.of("Tags"), Model.ofList(new ArrayList<>()), Model.of("Up to five")).setRequired(true);

        // when
        startInAForm(tags);

        // then
        TagTester text = tester.getTagByWicketId("text");
        assertThat(text.getAttribute("type")).isEqualTo("text");
        assertThat(tester.getTagByWicketId("label").getAttribute("for")).isEqualTo(text.getAttribute("id"));
        assertThat(text.getAttribute("aria-describedby")).isEqualTo(tester.getTagByWicketId("feedback").getAttribute("id"));
        assertThat(text.getAttribute("aria-required")).isEqualTo("true");
        assertThat(text.getAttribute("aria-invalid")).isEqualTo("false");
    }

    @Test
    void givenARequiredTagInput_whenSubmittedWithoutTags_thenTheBoxTheUserTypesInIsInvalid() {
        // given
        FormTester form = startInAForm(new OatTagInput("tags", "Tags", Model.ofList(new ArrayList<>())).setRequired(true));
        form.setValue("tags:input", "");

        // when
        form.submit();

        // then
        assertThat(tester.getTagByWicketId("text").getAttribute("aria-invalid")).isEqualTo("true");
    }

    @Test
    void givenATagInputNamedAfterAListPropertyOfTheFormsModel_whenRendered_thenItShowsThatList() {
        // given
        Form<Article> form = new Form<>("form", new CompoundPropertyModel<>(new Article()));
        form.add(new OatTagInput("tags"));

        // when
        tester.startComponentInPage(form, Markup.of(FORM_WITH_TAGS));

        // then
        assertThat(tester.getTagByWicketId("input").getAttribute("value")).isEqualTo("java,wicket");
    }

    @Test
    void givenATagInputNamedAfterAListPropertyOfTheFormsModel_whenSubmitted_thenThatListIsUpdated() {
        // given
        Article article = new Article();
        Form<Article> form = new Form<>("form", new CompoundPropertyModel<>(article));
        form.add(new OatTagInput("tags"));
        tester.startComponentInPage(form, Markup.of(FORM_WITH_TAGS));
        FormTester formTester = tester.newFormTester("form");
        formTester.setValue("tags:input", "java,oat");

        // when
        formTester.submit();

        // then
        assertThat(article.tags).containsExactly("java", "oat");
    }

    private FormTester startInAForm(OatTagInput tags) {
        Form<Void> form = new Form<>("form");
        form.add(tags);
        tester.startComponentInPage(form, Markup.of(FORM_WITH_TAGS));
        return tester.newFormTester("form");
    }

    public static class Article implements Serializable {
        public List<String> tags = List.of("java", "wicket");
    }
}
