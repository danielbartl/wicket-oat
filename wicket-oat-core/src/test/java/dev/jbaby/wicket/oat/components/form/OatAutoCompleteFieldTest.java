package dev.jbaby.wicket.oat.components.form;

import dev.jbaby.wicket.oat.components.OatDialog;
import org.apache.wicket.MarkupContainer;
import org.apache.wicket.markup.IMarkupResourceStreamProvider;
import org.apache.wicket.markup.Markup;
import org.apache.wicket.markup.html.WebPage;
import org.apache.wicket.markup.html.form.Form;
import org.apache.wicket.markup.html.panel.Fragment;
import org.apache.wicket.model.IModel;
import org.apache.wicket.model.Model;
import org.apache.wicket.request.Url;
import org.apache.wicket.util.resource.IResourceStream;
import org.apache.wicket.util.resource.StringResourceStream;
import org.apache.wicket.util.tester.FormTester;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

/**
 * OatAutoCompleteField: a text field that suggests matches from the server as the user types, and stores the
 * object chosen. Text that is no suggestion is rejected, unless the field accepts free text.
 */
class OatAutoCompleteFieldTest {

    // The script that sets up a field's suggestions, with the URL it asks them from
    private static final Pattern AUTOCOMPLETE_URL = Pattern.compile("new Wicket\\.AutoComplete\\(\\{\"u\":\"([^\"]+)\"");

    private static final Customer ACME_GMBH = new Customer(1, "ACME GmbH");
    private static final Customer ACME_LTD = new Customer(2, "Acme Ltd");
    private static final Customer GLOBEX = new Customer(3, "Globex");

    private final WicketTester tester = new WicketTester();

    @BeforeEach
    void inEnglish() {
        tester.getSession().setLocale(Locale.US);
    }

    @Test
    void givenAField_whenRendered_thenItsInputIsACollapsedComboboxWithoutTheBrowsersOwnSuggestions() {
        // given
        OatAutoCompleteField<Customer> customer = customerField(new Model<>());

        // when
        startInAForm(customer);

        // then: role and aria-expanded are Wicket's own ARIA support
        TagTester input = tester.getTagByWicketId("input");
        assertThat(input.getAttribute("autocomplete")).isEqualTo("off");
        assertThat(input.getAttribute("role")).isEqualTo("combobox");
        assertThat(input.getAttribute("aria-expanded")).isEqualTo("false");
    }

    @Test
    void givenAtMostOneSuggestion_whenTheUserTypesAcme_thenTheServerSuggestsTheFirstMatchOnly() {
        // given
        tester.startPage(new CustomerFormPage(customerField(new Model<>()).setMaxChoices(1)));

        // when
        type("acme");

        // then
        assertThat(tester.getLastResponseAsString()).contains("<li textvalue=\"ACME GmbH\"").doesNotContain("Acme Ltd");
    }

    @Test
    void givenTheTextOfASuggestionInAnotherCase_whenSubmitted_thenTheModelIsThatObject() {
        // given
        IModel<Customer> model = new Model<>();
        FormTester form = startInAForm(customerField(model));
        form.setValue("customer:input", "acme ltd");

        // when
        form.submit();

        // then
        assertThat(model.getObject()).isEqualTo(ACME_LTD);
    }

    @Test
    void givenAChosenObject_whenRendered_thenTheInputShowsItsDisplayText() {
        // given
        OatAutoCompleteField<Customer> customer = customerField(Model.of(ACME_LTD));

        // when
        startInAForm(customer);

        // then
        assertThat(tester.getTagByWicketId("input").getAttribute("value")).isEqualTo("Acme Ltd");
    }

    @Test
    void givenTextThatIsNoSuggestion_whenSubmitted_thenItIsRejectedAndTheModelKeepsItsObject() {
        // given
        IModel<Customer> model = Model.of(GLOBEX);
        FormTester form = startInAForm(customerField(model));
        form.setValue("customer:input", "Initech");

        // when
        form.submit();

        // then
        assertThat(model.getObject()).isEqualTo(GLOBEX);
        assertThat(tester.getTagByWicketId("feedback").getValue()).isEqualTo("Choose &#039;Customer&#039; from the suggestions.");
    }

    @Test
    void givenAFieldThatAcceptsFreeText_whenTextThatIsNoSuggestionIsSubmitted_thenTheModelIsThatText() {
        // given
        IModel<String> model = new Model<>();
        OatAutoCompleteField<String> city = new OatAutoCompleteField<>("city", "City", model)
                .setChoices(text -> List.of("Vienna", "Villach")).setFreeText(text -> text);
        FormTester form = startInAForm(city);
        form.setValue("city:input", "Graz");

        // when
        form.submit();

        // then
        assertThat(model.getObject()).isEqualTo("Graz");
    }

    @Test
    void givenAField_whenAtMostNoSuggestionsAreAskedFor_thenItIsRejected() {
        // given
        OatAutoCompleteField<Customer> customer = customerField(new Model<>());

        // when
        Throwable thrown = catchThrowable(() -> customer.setMaxChoices(0));

        // then
        assertThat(thrown).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void givenAnAutoCompleteAndAMultiSelectFieldInADialog_whenRendered_thenTheScriptThatLiftsTheirSuggestionsAboveTheDialogComesOnce() {
        // given: both kinds of field, as in an OatCrud editor
        FieldsDialogPage page = new FieldsDialogPage();

        // when
        tester.startPage(page);

        // then
        assertThat(tester.getLastResponseAsString()).contains("wicket-autocomplete");
        assertThat(tester.getLastResponseAsString().split("wicket-oat\\.js", -1)).hasSize(2);
    }

    private static OatAutoCompleteField<Customer> customerField(IModel<Customer> model) {
        return new OatAutoCompleteField<Customer>("customer", "Customer", model)
                .setChoices(OatAutoCompleteFieldTest::search).setDisplay(Customer::name);
    }

    private static List<Customer> search(String text) {
        return List.of(ACME_GMBH, ACME_LTD, GLOBEX).stream()
                .filter(customer -> customer.name().toLowerCase(Locale.ROOT).contains(text.toLowerCase(Locale.ROOT)))
                .toList();
    }

    /** What Wicket's script on the page asks the server as the user types. */
    private void type(String text) {
        Matcher script = AUTOCOMPLETE_URL.matcher(tester.getLastResponseAsString());
        assertThat(script.find()).as("the page sets up the field's suggestions").isTrue();
        tester.getRequest().getPostParameters().setParameterValue("q", text);
        tester.executeAjaxUrl(Url.parse(script.group(1)));
    }

    private FormTester startInAForm(OatAutoCompleteField<?> field) {
        Form<Void> form = new Form<>("form");
        form.add(field);
        tester.startComponentInPage(form, Markup.of("<form wicket:id='form'><div wicket:id='" + field.getId() + "'></div></form>"));
        return tester.newFormTester("form");
    }

    record Customer(long id, String name) implements Serializable {
    }

    /** A page with the customer field in a form, and the script that sets up its suggestions in its head. */
    public static class CustomerFormPage extends WebPage implements IMarkupResourceStreamProvider {

        public CustomerFormPage(OatAutoCompleteField<Customer> customer) {
            add(new Form<Void>("form").add(customer));
        }

        @Override
        public IResourceStream getMarkupResourceStream(MarkupContainer container, Class<?> containerClass) {
            return new StringResourceStream("<html><head></head><body><form wicket:id='form'><div wicket:id='customer'></div></form></body></html>");
        }
    }

    /** Both kinds of autocomplete field in a dialog. */
    public static class FieldsDialogPage extends WebPage implements IMarkupResourceStreamProvider {

        public FieldsDialogPage() {
            OatDialog dialog = new OatDialog("dialog", "Edit");
            Fragment fields = new Fragment(OatDialog.CONTENT_ID, "fields", this);
            fields.add(new OatAutoCompleteField<String>("one", "One", Model.of((String) null)).setChoices(text -> List.of("Alpha", "Beta")));
            fields.add(new OatMultiSelectField<String>("many", "Many", Model.ofList(new ArrayList<>())).setChoices(text -> List.of("Alpha", "Beta")));
            dialog.setContent(fields);
            add(dialog);
        }

        @Override
        public IResourceStream getMarkupResourceStream(MarkupContainer container, Class<?> containerClass) {
            return new StringResourceStream("<html><head></head><body><div wicket:id='dialog'></div>"
                    + "<wicket:fragment wicket:id='fields'><div wicket:id='one'></div><div wicket:id='many'></div></wicket:fragment>"
                    + "</body></html>");
        }
    }
}
