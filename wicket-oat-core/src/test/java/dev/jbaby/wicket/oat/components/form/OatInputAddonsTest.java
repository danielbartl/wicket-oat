package dev.jbaby.wicket.oat.components.form;

import org.apache.wicket.model.IModel;
import org.apache.wicket.model.Model;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** A field's prefix and suffix, such as https:// before a website or kg after a weight, around its input as a group. */
class OatInputAddonsTest {

    private final WicketTester tester = new WicketTester();

    @Test
    void givenAFieldWithoutPrefixNorSuffix_whenRendered_thenThereIsNoGroup() {
        // given
        OatTextField<String> field = new OatTextField<>("id", "Label", Model.of("Value"));

        // when
        tester.startComponentInPage(field);

        // then
        assertThat(tester.getLastResponseAsString()).doesNotContain("<fieldset").doesNotContain("group");
        assertThat(tester.getTagByWicketId("input").getAttribute("value")).isEqualTo("Value");
    }

    @Test
    void givenAPrefixAndASuffix_whenRendered_thenTheyAreLabelsForTheInputAroundItInAGroup() {
        // given
        OatTextField<String> website = new OatTextField<>("id", "Website", Model.of("example")).setPrefix("https://").setSuffix(".com");

        // when
        tester.startComponentInPage(website);

        // then
        TagTester group = tester.getTagByWicketId("group");
        assertThat(group.getName()).isEqualTo("fieldset");
        assertThat(group.getAttribute("class")).isEqualTo("group");
        String inputId = tester.getTagByWicketId("input").getAttribute("id");
        assertThat(tester.getTagByWicketId("prefix").getValue()).isEqualTo("https://");
        assertThat(tester.getTagByWicketId("prefix").getAttribute("for")).isEqualTo(inputId);
        assertThat(tester.getTagByWicketId("suffix").getValue()).isEqualTo(".com");
        assertThat(tester.getTagByWicketId("suffix").getAttribute("for")).isEqualTo(inputId);
    }

    @Test
    void givenAPrefixAndASuffix_whenRendered_thenTheInputKeepsItsUsualName() {
        // given: the group is transparent
        OatTextField<String> website = new OatTextField<>("id", "Website", Model.of("example")).setPrefix("https://").setSuffix(".com");

        // when
        tester.startComponentInPage(website);

        // then
        assertThat(tester.getTagByWicketId("input").getAttribute("name")).isEqualTo("id:input");
    }

    @Test
    void givenOnlyASuffix_whenRendered_thenTheGroupHasNoPrefix() {
        // given
        OatNumberField<Integer> weight = new OatNumberField<Integer>("id", "Weight", Model.of(5)).setSuffix("kg");

        // when
        tester.startComponentInPage(weight);

        // then
        assertThat(tester.getTagByWicketId("group")).isNotNull();
        assertThat(tester.getTagByWicketId("prefix")).isNull();
        assertThat(tester.getTagByWicketId("suffix").getValue()).isEqualTo("kg");
    }

    @Test
    void givenASuffixFromAModel_whenRendered_thenItShowsTheModelsValue() {
        // given
        OatNumberField<Integer> weight = new OatNumberField<Integer>("id", "Weight", Model.of(5)).setSuffix(Model.of("kg"));

        // when
        tester.startComponentInPage(weight);

        // then
        assertThat(tester.getTagByWicketId("suffix").getValue()).isEqualTo("kg");
    }

    @Test
    void givenASuffixFromAModelThatBecameEmpty_whenRenderedAgain_thenThereIsNoSuffixNorGroup() {
        // given
        IModel<String> unit = Model.of("kg");
        OatNumberField<Integer> weight = new OatNumberField<Integer>("id", "Weight", Model.of(5)).setSuffix(unit);
        tester.startComponentInPage(weight);
        unit.setObject(null);

        // when
        tester.startComponentInPage(weight);

        // then
        assertThat(tester.getTagByWicketId("suffix")).isNull();
        assertThat(tester.getLastResponseAsString()).doesNotContain("<fieldset");
    }

    @Test
    void givenFieldsInAFormWithACompoundPropertyModel_whenRendered_thenTheirPrefixAndSuffixAreNotLookedUpOnTheBean() {
        // given: Person has no prefix nor suffix property, which would fail if they were looked up

        // when
        tester.startPage(FieldTestPage.class);

        // then
        assertThat(tester.getTagByWicketId("prefix")).isNull();
        assertThat(tester.getTagByWicketId("suffix")).isNull();
    }
}
