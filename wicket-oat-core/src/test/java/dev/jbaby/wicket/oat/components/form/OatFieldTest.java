package dev.jbaby.wicket.oat.components.form;

import org.apache.wicket.AttributeModifier;
import org.apache.wicket.ajax.AjaxRequestTarget;
import org.apache.wicket.ajax.form.AjaxFormComponentUpdatingBehavior;
import org.apache.wicket.markup.Markup;
import org.apache.wicket.markup.html.form.Form;
import org.apache.wicket.model.Model;
import org.apache.wicket.util.tester.FormTester;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.apache.wicket.validation.validator.PatternValidator;
import org.apache.wicket.validation.validator.StringValidator;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * What every Oat field does, shown with text fields: a panel with a label, the input and a feedback slot for a hint
 * or an error, working as a Wicket form component would. FieldTestPage has the fields name (required, labelled
 * "Full name" in its .properties file), age, nickname (unlabelled) and active, in a form on a Person.
 */
class OatFieldTest {

    private static final String NAME_IN_A_FORM = "<form wicket:id='form'><div wicket:id='name'></div></form>";

    private final WicketTester tester = new WicketTester();

    // --- Rendering ---

    @Test
    void givenATextFieldWithALabelAndAValue_whenRendered_thenTheLabelShowsAndTheInputHasTheValue() {
        // given
        OatTextField<String> field = new OatTextField<>("id", "Label", Model.of("Value"));

        // when
        tester.startComponentInPage(field);

        // then
        assertThat(tester.getTagByWicketId("label").getValue()).isEqualTo("Label");
        assertThat(tester.getTagByWicketId("input").getAttribute("value")).isEqualTo("Value");
    }

    @Test
    void givenATextField_whenRendered_thenTheLabelIsForTheInput() {
        // given
        OatTextField<String> field = new OatTextField<>("id", "Label", Model.of(""));

        // when
        tester.startComponentInPage(field);

        // then
        assertThat(tester.getTagByWicketId("label").getAttribute("for")).isEqualTo(tester.getTagByWicketId("input").getAttribute("id"));
    }

    @Test
    void givenALabelAndAHint_whenRendered_thenTheHintShowsInTheFeedbackSlot() {
        // given
        OatDateField field = new OatDateField("id", Model.of("Date"), Model.of(LocalDate.of(2023, 10, 27)), Model.of("Pick a date"));

        // when
        tester.startComponentInPage(field);

        // then
        assertThat(tester.getTagByWicketId("label").getValue()).isEqualTo("Date");
        assertThat(tester.getTagByWicketId("feedback").getValue()).isEqualTo("Pick a date");
    }

    @Test
    void givenAFieldOnAPage_whenRendered_thenItIsATagOfItsOwnWithAnIdKeepingTheAttributesOfTheMarkup() {
        // given: the name field's tag has class="span-2" in FieldTestPage.html

        // when
        tester.startPage(FieldTestPage.class);

        // then
        TagTester name = tester.getTagByWicketId("name");
        assertThat(name.getAttribute("id")).isNotBlank();
        assertThat(name.getAttribute("class")).isEqualTo("span-2");
    }

    @Test
    void givenATextFieldEmail_whenRendered_thenItsInputIsNamedByItsShortPath() {
        // given
        OatTextField<String> email = new OatTextField<>("email", "Email", Model.of(""));

        // when
        tester.startComponentInPage(email);

        // then
        assertThat(tester.getTagByWicketId("input").getAttribute("name")).isEqualTo("email:input");
    }

    @Test
    void givenATextFieldRendered_whenRenderedThreeTimesMore_thenItsTagsAreAsTheFirstTime() {
        // given: nothing it adds while rendering is added again
        tester.startComponentInPage(new OatTextField<>("id", "Label", Model.of("Value")).setRequired(true));
        String firstTime = fieldTags();

        // when
        for (int i = 0; i < 3; i++) {
            tester.startPage(tester.getLastRenderedPage());
        }

        // then
        assertThat(fieldTags()).isEqualTo(firstTime);
    }

    // --- Labels ---

    @Test
    void givenFieldsOnAPage_whenRendered_thenTheirLabelsAreLookedUpByTheirIdsOrAreTheIds() {
        // given: name and age are in FieldTestPage.properties, nickname isn't

        // when
        tester.startPage(FieldTestPage.class);

        // then
        assertThat(labelOf("name")).isEqualTo("Full name");
        assertThat(labelOf("age")).isEqualTo("Age");
        assertThat(labelOf("nickname")).isEqualTo("nickname");
    }

    @Test
    void givenALabelSetAfterwards_whenRendered_thenTheLabelShows() {
        // given
        OatTextField<String> field = new OatTextField<String>("id", Model.of("")).setLabel(Model.of("Email"));

        // when
        tester.startComponentInPage(field);

        // then
        assertThat(tester.getTagByWicketId("label").getValue()).isEqualTo("Email");
    }

    @Test
    void givenALabelSetAfterwardsOnARequiredField_whenSubmittedEmpty_thenTheErrorNamesTheFieldByIt() {
        // given
        FormTester form = inAForm(new OatTextField<String>("name", Model.of("")).setLabel(Model.of("Email")).setRequired(true));

        // when
        form.submit();

        // then
        assertThat(tester.getTagByWicketId("feedback").getValue()).isEqualTo("&#039;Email&#039; is required.");
    }

    @Test
    void givenALabelFromTheResources_whenTheRequiredFieldIsSubmittedEmpty_thenTheErrorNamesTheFieldByIt() {
        // given
        tester.startPage(FieldTestPage.class);
        FormTester form = tester.newFormTester("form");
        form.setValue("name:input", "");

        // when
        form.submit();

        // then
        assertThat(feedbackOf("name")).isEqualTo("&#039;Full name&#039; is required.");
    }

    // --- Required ---

    @Test
    void givenARequiredField_whenRendered_thenItIsMarkedRequiredWithoutTheBrowsersOwnCheck() {
        // given
        OatTextField<String> field = new OatTextField<String>("id", "Label", Model.of("")).setRequired(true);

        // when
        tester.startComponentInPage(field);

        // then
        TagTester input = tester.getTagByWicketId("input");
        assertThat(input.getAttribute("aria-required")).isEqualTo("true");
        assertThat(input.getAttribute("required")).isNull();
        assertThat(tester.getTagByWicketId("container").getAttribute("data-required")).isEmpty();
    }

    @Test
    void givenAFieldWithAPatternValidator_whenRendered_thenTheBrowserIsLeftNoPatternToCheck() {
        // given
        OatTextField<String> field = new OatTextField<>("id", "Code", Model.of(""));
        field.addValidator(new PatternValidator("[A-Z]{3}"));

        // when
        tester.startComponentInPage(field);

        // then
        assertThat(tester.getTagByWicketId("input").getAttribute("pattern")).isNull();
    }

    @Test
    void givenAFieldWithAPatternValidator_whenAValueNotMatchingIsSubmitted_thenTheFieldShowsTheError() {
        // given
        Model<String> name = Model.of("");
        OatTextField<String> field = new OatTextField<>("name", "Code", name);
        field.addValidator(new PatternValidator("[A-Z]{3}"));
        FormTester form = inAForm(field);
        form.setValue("name:input", "abc");

        // when
        form.submit();

        // then
        assertThat(tester.getTagByWicketId("container").getAttribute("data-field")).isEqualTo("error");
        assertThat(tester.getTagByWicketId("feedback").getValue()).contains("Code");
        assertThat(name.getObject()).isEmpty();
    }

    @Test
    void givenAnOptionalField_whenRendered_thenItIsNotMarkedRequired() {
        // given
        OatTextField<String> field = new OatTextField<>("id", "Label", Model.of(""));

        // when
        tester.startComponentInPage(field);

        // then
        assertThat(tester.getTagByWicketId("input").getAttribute("aria-required")).isNull();
        assertThat(tester.getTagByWicketId("container").getAttribute("data-required")).isNull();
    }

    // --- Validation ---

    @Test
    void givenARequiredField_whenRendered_thenItIsNotInError() {
        // given
        OatTextField<String> name = new OatTextField<String>("name", "Name", Model.of("")).setRequired(true);

        // when
        inAForm(name);

        // then
        assertThat(tester.getTagByWicketId("container").getAttribute("data-field")).isEmpty();
        assertThat(tester.getTagByWicketId("input").getAttribute("aria-invalid")).isEqualTo("false");
    }

    @Test
    void givenARequiredField_whenSubmittedEmpty_thenItIsInError() {
        // given
        FormTester form = inAForm(new OatTextField<String>("name", "Name", Model.of("")).setRequired(true));
        form.setValue("name:input", "");

        // when
        form.submit();

        // then
        assertThat(tester.getTagByWicketId("container").getAttribute("data-field")).isEqualTo("error");
        assertThat(tester.getTagByWicketId("input").getAttribute("aria-invalid")).isEqualTo("true");
    }

    @Test
    void givenARequiredFieldInError_whenSubmittedWithAValue_thenItIsNoLongerInErrorAndTheModelHasTheValue() {
        // given
        Model<String> name = Model.of("");
        FormTester empty = inAForm(new OatTextField<String>("name", "Name", name).setRequired(true));
        empty.setValue("name:input", "");
        empty.submit();
        FormTester form = tester.newFormTester("form");
        form.setValue("name:input", "Ada");

        // when
        form.submit();

        // then
        assertThat(tester.getTagByWicketId("container").getAttribute("data-field")).isEmpty();
        assertThat(tester.getTagByWicketId("input").getAttribute("aria-invalid")).isEqualTo("false");
        assertThat(name.getObject()).isEqualTo("Ada");
    }

    @Test
    void givenAValidatorAddedToTheField_whenATooLongValueIsSubmitted_thenTheInputIsValidatedByIt() {
        // given
        Model<String> name = Model.of("");
        OatTextField<String> field = new OatTextField<>("name", "Name", name);
        field.add(StringValidator.maximumLength(3));
        FormTester form = inAForm(field);
        form.setValue("name:input", "Ada L");

        // when
        form.submit();

        // then
        assertThat(tester.getTagByWicketId("feedback").getValue()).isEqualTo("The value of &#039;Name&#039; is longer than the maximum of 3 characters.");
        assertThat(name.getObject()).isEmpty();
    }

    @Test
    void givenAFieldOnAPage_whenSubmittedEmptyOverAjax_thenTheFieldIsSentBackInError() {
        // given
        tester.startPage(FieldTestPage.class);
        tester.newFormTester("form").setValue("name:input", "");

        // when
        tester.executeAjaxEvent("form:submit", "click");

        // then
        assertThat(tester.getLastResponseAsString()).contains("data-field=\"error\"").contains("&#039;Full name&#039; is required.");
    }

    // --- Models ---

    @Test
    void givenAFormWithACompoundPropertyModel_whenRendered_thenEachFieldShowsThePropertyNamedByItsId() {
        // given
        FieldTestPage page = new FieldTestPage();
        page.person.name = "Ada";
        page.person.age = 36;

        // when
        tester.startPage(page);

        // then
        assertThat(inputOf("name").getAttribute("value")).isEqualTo("Ada");
        assertThat(inputOf("age").getAttribute("value")).isEqualTo("36");
    }

    @Test
    void givenAFormWithACompoundPropertyModel_whenSubmitted_thenEachPropertyGetsItsFieldsValueConvertedToItsType() {
        // given
        FieldTestPage page = tester.startPage(new FieldTestPage());
        FormTester form = tester.newFormTester("form");
        form.setValue("name:input", "Grace");
        form.setValue("age:input", "42");
        form.setValue("active:input", "true");

        // when
        form.submit();

        // then
        assertThat(page.person.name).isEqualTo("Grace");
        assertThat(page.person.age).isEqualTo(42);
        assertThat(page.person.active).isTrue();
    }

    // --- Adding to a field ---

    @Test
    void givenAnAjaxChangeBehaviorAddedToTheField_whenTheInputChanges_thenItRunsWithTheNewValue() {
        // given
        List<String> updates = new ArrayList<>();
        Model<String> name = Model.of("");
        OatTextField<String> field = new OatTextField<>("name", "Name", name);
        field.add(new AjaxFormComponentUpdatingBehavior("change") {
            @Override
            protected void onUpdate(AjaxRequestTarget target) {
                updates.add(name.getObject());
            }
        });
        inAForm(field);
        tester.getRequest().getPostParameters().setParameterValue("name:input", "Ada");

        // when
        tester.executeAjaxEvent("form:name:input", "change");

        // then
        assertThat(updates).containsExactly("Ada");
    }

    @Test
    void givenAnAttributeAddedToTheField_whenRendered_thenTheFieldsOwnTagHasIt() {
        // given
        OatTextField<String> field = new OatTextField<>("id", "Label", Model.of(""));
        field.add(AttributeModifier.append("class", "wide"));

        // when
        tester.startComponentInPage(field);

        // then
        assertThat(tester.getTagByWicketId("id").getAttribute("class")).isEqualTo("wide");
        assertThat(tester.getTagByWicketId("input").getAttributeContains("class", "wide")).isFalse();
    }

    @Test
    void givenAFieldWithALabelAndNoPlaceholder_whenRendered_thenTheLabelIsNotRepeatedAsThePlaceholder() {
        // given
        OatTextField<String> field = new OatTextField<>("id", "Email", Model.of(""));

        // when
        tester.startComponentInPage(field);

        // then
        assertThat(tester.getTagByWicketId("input").getAttribute("placeholder")).isNull();
    }

    @Test
    void givenAPlaceholderTheSameAsTheLabel_whenRendered_thenTheInputHasIt() {
        // given
        OatTextField<String> field = new OatTextField<String>("id", "Email", Model.of("")).setPlaceholder("Email");

        // when
        tester.startComponentInPage(field);

        // then
        assertThat(tester.getTagByWicketId("input").getAttribute("placeholder")).isEqualTo("Email");
    }

    @Test
    void givenAnAttributeAddedToTheInputAndAPlaceholder_whenRendered_thenTheInputHasThemAndTheFieldsTagNot() {
        // given
        OatTextField<String> field = new OatTextField<String>("id", "Email", Model.of(""))
                .addToInput(AttributeModifier.replace("autocomplete", "email"))
                .setPlaceholder("you@example.com");

        // when
        tester.startComponentInPage(field);

        // then
        TagTester input = tester.getTagByWicketId("input");
        assertThat(input.getAttribute("autocomplete")).isEqualTo("email");
        assertThat(input.getAttribute("placeholder")).isEqualTo("you@example.com");
        assertThat(tester.getTagByWicketId("id").getAttribute("autocomplete")).isNull();
    }

    @Test
    void givenANumberFieldSetUpByChainedSetters_whenRendered_thenEverySettingShows() {
        // given: this only compiles if each setter returns the field's own type
        OatNumberField<Integer> number = new OatNumberField<Integer>("n", Model.of(1)).setRequired(true).setMin(0).setMax(10)
                .setLabel(Model.of("Count"));

        // when
        tester.startComponentInPage(number);

        // then
        TagTester input = tester.getTagByWicketId("input");
        assertThat(input.getAttribute("aria-required")).isEqualTo("true");
        assertThat(input.getAttribute("min")).isEqualTo("0");
        assertThat(input.getAttribute("max")).isEqualTo("10");
        assertThat(tester.getTagByWicketId("label").getValue()).isEqualTo("Count");
    }

    private FormTester inAForm(OatTextField<String> field) {
        Form<Void> form = new Form<>("form");
        form.add(field);
        tester.startComponentInPage(form, Markup.of(NAME_IN_A_FORM));
        return tester.newFormTester("form");
    }

    /** The field's own tag, its label, input and feedback slot, as rendered. */
    private String fieldTags() {
        return List.of("id", "container", "label", "input", "feedback").stream()
                .map(id -> tester.getTagByWicketId(id))
                .map(tag -> tag.getName() + tag.getAttribute("class") + tag.getAttribute("aria-describedby") + tag.getAttribute("aria-required")
                        + tag.getAttribute("data-required") + tag.getAttribute("aria-invalid"))
                .toList().toString();
    }

    private String labelOf(String field) {
        return tester.getTagByWicketId(field).getChild("wicket:id", "label").getValue();
    }

    private String feedbackOf(String field) {
        return tester.getTagByWicketId(field).getChild("wicket:id", "feedback").getValue();
    }

    /** The input of the field with the id; inputs are named by their path in the form. */
    private TagTester inputOf(String field) {
        return TagTester.createTagByAttribute(tester.getLastResponseAsString(), "name", field + ":input");
    }
}
