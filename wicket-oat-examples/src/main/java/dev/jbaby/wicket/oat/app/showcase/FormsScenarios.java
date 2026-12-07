package dev.jbaby.wicket.oat.app.showcase;

import dev.jbaby.wicket.oat.Oat;
import dev.jbaby.wicket.oat.app.PhoneInput;
import dev.jbaby.wicket.oat.components.OatFeedbackPanel;
import dev.jbaby.wicket.oat.components.OatFieldset;
import dev.jbaby.wicket.oat.components.OatLoginForm;
import dev.jbaby.wicket.oat.components.OatSubmitButton;
import dev.jbaby.wicket.oat.components.form.DateRange;
import dev.jbaby.wicket.oat.components.form.OatAutoCompleteField;
import dev.jbaby.wicket.oat.components.form.OatCustomField;
import dev.jbaby.wicket.oat.components.form.OatDateRangeField;
import dev.jbaby.wicket.oat.components.form.OatEmailField;
import dev.jbaby.wicket.oat.components.form.OatFileDropzone;
import dev.jbaby.wicket.oat.components.form.OatMoneyField;
import dev.jbaby.wicket.oat.components.form.OatMultiSelectField;
import dev.jbaby.wicket.oat.components.form.OatRadioChoice;
import dev.jbaby.wicket.oat.components.form.OatRatingField;
import dev.jbaby.wicket.oat.components.form.OatSwitch;
import dev.jbaby.wicket.oat.components.form.OatTagInput;
import dev.jbaby.wicket.oat.components.form.OatTextField;
import org.apache.wicket.MarkupContainer;
import org.apache.wicket.markup.html.form.Form;
import org.apache.wicket.model.Model;
import org.apache.wicket.model.util.ListModel;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Currency;
import java.util.List;
import java.util.Locale;

/** The showcase's Forms group: fields, choices, addons, pickers and a form's errors. */
final class FormsScenarios {

    private FormsScenarios() {
    }

    static List<Scenario> all() {
        return List.of(
                Scenario.of("text-field", "OatTextField / OatEmailField / …", "new OatEmailField(\"email\").setRequired(true)", """
                        <form wicket:id="form"><div wicket:id="email"></div></form>""", c -> form(c).add(
                        new OatEmailField("email", Model.of("Email"), Model.of(), Model.of("We'll never share it."))
                                .setPlaceholder("you@example.com").setRequired(true))).asBlock(),

                Scenario.of("switch", "OatSwitch", "new OatSwitch(id, label, model)", """
                        <form wicket:id="form"><div wicket:id="notify"></div></form>""", c -> form(c).add(
                        new OatSwitch("notify", "Email notifications", Model.of(true)))),

                Scenario.of("tag-input", "OatTagInput", "new OatTagInput(id, label, listModel)", """
                        <form wicket:id="form"><div wicket:id="tags"></div></form>""", c -> form(c).add(
                        new OatTagInput("tags", "Tags", new ListModel<>(new ArrayList<>(List.of("apple", "mango")))))).asBlock(),

                Scenario.of("radio-choice", "OatRadioChoice / OatCheckBoxMultipleChoice", "new OatRadioChoice<>(id, label, model, choices)", """
                        <form wicket:id="form"><div wicket:id="size"></div></form>""", c -> form(c).add(
                        new OatRadioChoice<>("size", "Size", Model.of("Medium"), Model.ofList(List.of("Small", "Medium", "Large"))))).asBlock(),

                Scenario.of("file-dropzone", "OatFileDropzone", "new OatFileDropzone(id, label, model)", """
                        <form wicket:id="form"><div wicket:id="files"></div></form>""", c -> {
                    Form<Void> form = form(c);
                    form.setMultiPart(true);
                    form.add(new OatFileDropzone("files", "Attachments", new ListModel<>()));
                }).asBlock(),

                Scenario.of("money-field", "OatMoneyField / OatPercentField / addons",
                        "new OatMoneyField(id).setCurrency(EUR) · field.setPrefix(\"https://\")", """
                        <form wicket:id="form" class="vstack gap-4"><div wicket:id="price"></div><div wicket:id="website"></div></form>""", c -> form(c).add(
                        new OatMoneyField("price", "Price", Model.of(new BigDecimal("1234.50"))).setCurrency(Currency.getInstance("EUR")),
                        new OatTextField<String>("website", "Website", Model.of()).setPrefix("https://").setPlaceholder("example.com"))).asBlock(),

                Scenario.of("date-range", "OatDateRangeField", "new OatDateRangeField(id, label, rangeModel).setRequired(true)", """
                        <form wicket:id="form"><div wicket:id="delivery"></div></form>""", c -> form(c).add(
                        new OatDateRangeField("delivery", "Delivery window",
                                Model.of(new DateRange(LocalDate.of(2026, 11, 2), LocalDate.of(2026, 11, 6)))).setRequired(true))).asBlock(),

                Scenario.of("autocomplete", "OatAutoCompleteField", ".setChoices(text -> customers.search(text)).setDisplay(Customer::name)", """
                        <form wicket:id="form"><div wicket:id="customer"></div></form>""", c -> form(c).add(
                        new OatAutoCompleteField<String>("customer", Model.of("Customer"), Model.of(), Model.of("Type e.g. \"ac\"."))
                                .setChoices(text -> search(CUSTOMERS, text)))).asBlock(),

                Scenario.of("login-form", "OatLoginForm", "protected boolean signIn(String user, String password, boolean rememberMe)", """
                        <div wicket:id="login"></div>""", c -> c.add(
                        OatLoginForm.signIn("login", (user, password) -> false))).asBlock(),

                Scenario.of("custom-field", "OatCustomField", "new OatCustomField<>(\"phone\", PhoneInput::new)", """
                        <form wicket:id="form"><div wicket:id="phone"></div></form>""", c -> form(c).add(
                        new OatCustomField<String>("phone", "Phone", Model.of(), PhoneInput::new))).asBlock(),

                Scenario.of("suggestions", "Suggestions", "field.setSuggestions(List.of(\"Call\", \"Meeting\", \"Email\"))", """
                        <form wicket:id="form"><div wicket:id="type"></div></form>""", c -> form(c).add(
                        new OatTextField<String>("type", "Type", Model.of())
                                .setSuggestions(List.of("Call", "Meeting", "Email", "Complaint"))
                                .setPlaceholder("Start typing…"))).asBlock(),

                Scenario.of("fieldset", "OatFieldset + grid behaviors", "fieldset.add(Oat.Behaviors.row()) · field.add(Oat.Behaviors.col(8))", """
                        <form wicket:id="form">
                            <fieldset wicket:id="billing">
                                <div wicket:id="street"></div>
                                <div wicket:id="city"></div>
                            </fieldset>
                        </form>""", c -> {
                    OatFieldset billing = new OatFieldset("billing", "Billing address");
                    billing.add(Oat.Behaviors.row());
                    billing.add(new OatTextField<>("street", "Street", Model.of("Main Street 1")).add(Oat.Behaviors.col(8)),
                            new OatTextField<>("city", "City", Model.of("Vienna")).add(Oat.Behaviors.col(4)));
                    form(c).add(billing);
                }).asBlock().asWide(),

                Scenario.of("multi-select", "OatMultiSelectField", ".setChoices(text -> users.search(text)).setDisplay(User::name)", """
                        <form wicket:id="form"><div wicket:id="notify"></div></form>""", c -> form(c).add(
                        new OatMultiSelectField<String>("notify", "Notify", new ListModel<>(new ArrayList<>(List.of("Sam Rivera", "Robin Chen"))))
                                .setChoices(text -> search(COLLEAGUES, text)))).asBlock(),

                Scenario.of("rating-field", "OatRatingField", "new OatRatingField(\"rating\", \"How did we do?\", Model.of()).setRequired(true)", """
                        <form wicket:id="form"><div wicket:id="rating"></div></form>""", c -> form(c).add(
                        new OatRatingField("rating", "How did we do?", Model.of()).setRequired(true))).asBlock(),

                Scenario.of("form-errors", "Form errors after any Ajax submit",
                        "OatSubmitButton.onSubmit(id, label, onSubmit) · new OatFeedbackPanel(\"formFeedback\", form)", """
                        <form wicket:id="form" class="vstack gap-4">
                            <div wicket:id="formFeedback"></div>
                            <div wicket:id="fullName"></div>
                            <div wicket:id="email"></div>
                            <footer><button wicket:id="register"></button></footer>
                        </form>""", c -> {
                    Form<Void> form = form(c);
                    OatTextField<String> fullName = new OatTextField<String>("fullName", "Full name", Model.of()).setRequired(true);
                    form.add(new OatFeedbackPanel("formFeedback", form), fullName,
                            new OatEmailField("email", Model.of("Email"), Model.of("ada@example.com"), Model.of("Your ticket goes here."))
                                    .setRequired(true),
                            OatSubmitButton.onSubmit("register", "Register", Scenarios.NOTHING,
                                    target -> form.error("Please fix the errors in the form.")));
                    // As after submitting it without a name: the field's own error, and the form's
                    fullName.getInput().validate();
                    form.error("Please fix the errors in the form.");
                }).asBlock());
    }

    // The form the scenario's fields are in
    private static Form<Void> form(MarkupContainer container) {
        Form<Void> form = new Form<>("form");
        container.add(form);
        return form;
    }

    private static List<String> search(List<String> names, String text) {
        String lower = text.toLowerCase(Locale.ROOT);
        return names.stream().filter(name -> name.toLowerCase(Locale.ROOT).contains(lower)).toList();
    }

    private static final List<String> CUSTOMERS = List.of("ACME GmbH", "Acme Logistics", "Globex", "Initech", "Wayne Enterprises");

    private static final List<String> COLLEAGUES = List.of("Sam Rivera", "Robin Chen", "Alex Kim", "Jordan Lee", "Mira Novak");
}
