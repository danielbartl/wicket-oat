package dev.jbaby.wicket.oat.components.form;

import dev.jbaby.wicket.oat.components.OatSubmitButton;
import org.apache.wicket.MarkupContainer;
import org.apache.wicket.ajax.AjaxRequestTarget;
import org.apache.wicket.ajax.form.AjaxFormComponentUpdatingBehavior;
import org.apache.wicket.ajax.markup.html.AjaxLink;
import org.apache.wicket.ajax.markup.html.form.AjaxButton;
import org.apache.wicket.event.Broadcast;
import org.apache.wicket.feedback.DefaultCleanupFeedbackMessageFilter;
import org.apache.wicket.markup.IMarkupResourceStreamProvider;
import org.apache.wicket.markup.html.WebPage;
import org.apache.wicket.markup.html.form.Form;
import org.apache.wicket.markup.html.form.FormComponentPanel;
import org.apache.wicket.markup.html.form.TextField;
import org.apache.wicket.model.IModel;
import org.apache.wicket.model.Model;
import org.apache.wicket.model.util.ListModel;
import org.apache.wicket.util.resource.IResourceStream;
import org.apache.wicket.util.resource.StringResourceStream;
import org.apache.wicket.util.tester.FormTester;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.apache.wicket.validation.validator.StringValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Oat fields show the errors of an Ajax request themselves, without the handler adding them to the
 * AjaxRequestTarget: a script updates the field's feedback slot, so nothing is rendered again. ErrorsPage has a
 * required Name, a Code of three letters validated on its own when it loses the focus, an Amount typed into an
 * inner input, and buttons whose handlers add nothing (save), add the form (saveAndAdd), send the target on
 * (saveAndSend) or skip validation (cancel), and a link outside the form (elsewhere).
 */
class AjaxFieldErrorsTest {

    private final WicketTester tester = new WicketTester();

    @BeforeEach
    void asInProduction() {
        // Wicket removes the messages it showed at the end of a request; WicketTester keeps them unless told to
        tester.getApplication().getApplicationSettings().setFeedbackMessageCleanupFilter(new DefaultCleanupFeedbackMessageFilter());
    }

    // --- Errors appear and go ---

    @Test
    void givenAPageWithOatFields_whenRendered_thenWicketOatsScriptIsThereToShowTheirErrors() {
        // given
        ErrorsPage page = new ErrorsPage();

        // when
        tester.startPage(page);

        // then
        assertThat(tester.getLastResponseAsString()).contains("OatAppLayout/wicket-oat");
    }

    @Test
    void givenAnEmptyRequiredName_whenSavedByAHandlerAddingNothing_thenTheResponseShowsTheErrorOnTheField() {
        // given
        startErrorsPage();

        // when
        save("save", "");

        // then
        assertThat(response()).contains(fieldFeedback("name", "'Name' is required.", true));
    }

    @Test
    void givenAnEmptyRequiredName_whenSavedByAHandlerAddingNothing_thenNothingIsRenderedAgainSoTheInputKeepsItsFocusAndText() {
        // given: so the message also stays the same live region for screen readers
        startErrorsPage();

        // when
        save("save", "");

        // then
        assertThat(response())
                .doesNotContain("<component id=\"" + ids.field("name") + "\"")
                .doesNotContain("<component id=\"" + ids.input("name") + "\"")
                .doesNotContain("<component id=\"" + ids.feedback("name") + "\"");
    }

    @Test
    void givenAnErrorShownOverAjax_whenThePageRendersAgain_thenTheErrorIsGoneAsItCountedAsShown() {
        // given
        ErrorsPage page = startErrorsPage();
        save("save", "");

        // when
        tester.startPage(page);

        // then
        assertThat(feedbackOf("name")).isBlank();
    }

    @Test
    void givenAnErrorShown_whenSavedWithTheErrorFixed_thenTheResponseClearsTheError() {
        // given
        startErrorsPage();
        save("save", "");

        // when
        save("save", "Ada");

        // then
        assertThat(response()).contains(fieldFeedback("name", "", false)).doesNotContain("is required.");
    }

    @Test
    void givenAnErrorShown_whenSavedWithTheSameErrorAgain_thenNothingIsSentAgain() {
        // given
        startErrorsPage();
        save("save", "");

        // when
        save("save", "");

        // then
        assertThat(response()).doesNotContain("<component").doesNotContain("WicketOat.fieldFeedback");
    }

    @Test
    void givenTheSameErrorShownTwice_whenThePageRendersAgain_thenTheErrorIsGoneAsItCountedAsShownAgain() {
        // given
        ErrorsPage page = startErrorsPage();
        save("save", "");
        save("save", "");

        // when
        tester.startPage(page);

        // then
        assertThat(feedbackOf("name")).isBlank();
    }

    // --- Other requests leave errors alone ---

    @Test
    void givenAnErrorShown_whenAnotherAjaxRequestIsMade_thenTheErrorIsLeftAlone() {
        // given
        startErrorsPage();
        save("save", "");

        // when
        tester.clickLink("elsewhere");

        // then
        assertThat(response()).doesNotContain("<component").doesNotContain("WicketOat.fieldFeedback");
    }

    @Test
    void givenAnErrorShownAndAnotherAjaxRequestMade_whenSavedWithTheErrorFixed_thenTheResponseClearsTheError() {
        // given
        startErrorsPage();
        save("save", "");
        tester.clickLink("elsewhere");

        // when
        save("save", "Ada");

        // then
        assertThat(response()).contains(fieldFeedback("name", "", false));
    }

    @Test
    void givenAnErrorShown_whenAButtonSkippingValidationIsClicked_thenTheErrorIsLeftAlone() {
        // given
        startErrorsPage();
        save("save", "");

        // when
        save("cancel", "Ada");

        // then
        assertThat(response()).doesNotContain("WicketOat.fieldFeedback");
    }

    @Test
    void givenARequiredFileUpload_whenSavedWithoutFiles_thenTheResponseShowsItsError() {
        // given
        tester.startPage(new UploadPage());
        ids = new MarkupIds(tester);

        // when
        tester.executeAjaxEvent("form:save", "click");

        // then
        assertThat(response()).contains(anyFieldFeedback("files"));
    }

    @Test
    void givenAFileUploadsErrorShown_whenAnotherAjaxRequestIsMade_thenTheErrorIsLeftAlone() {
        // given: even though Wicket set the upload's model to null as it detached the input
        tester.startPage(new UploadPage());
        tester.executeAjaxEvent("form:save", "click");

        // when
        tester.clickLink("elsewhere");

        // then
        assertThat(response()).doesNotContain("WicketOat.fieldFeedback");
    }

    // --- A field validated on its own ---

    @Test
    void givenACodeOfThreeLetters_whenTwoAreTypedAndItLosesTheFocus_thenTheResponseShowsTheErrorOnTheCodeAlone() {
        // given
        startErrorsPage();

        // when
        leaveCode("ab");

        // then
        assertThat(response())
                .containsPattern(Pattern.quote(anyFieldFeedback("code")) + ",\"[^\"]+\",\"[^\"]*Code[^\"]*\",true\\)")
                .doesNotContain(anyFieldFeedback("name"));
    }

    @Test
    void givenTheCodesErrorShown_whenThreeLettersAreTypedAndItLosesTheFocus_thenTheResponseShowsItsHintAgain() {
        // given
        startErrorsPage();
        leaveCode("ab");

        // when
        leaveCode("abc");

        // then
        assertThat(response()).contains(fieldFeedback("code", "Three letters", false));
    }

    // --- Handlers that render the field themselves ---

    @Test
    void givenAHandlerAddingTheForm_whenSavedWithAnError_thenTheFieldIsRenderedOnceWithTheFormInsteadOfUpdatedByTheScript() {
        // given
        startErrorsPage();

        // when
        save("saveAndAdd", "");

        // then
        tester.assertComponentOnAjaxResponse("form");
        assertThat(count("is required.")).isEqualTo(1);
        assertThat(response()).contains("data-field=\"error\"").doesNotContain("WicketOat.fieldFeedback");
    }

    @Test
    void givenAHandlerSendingTheTargetOn_whenSavedWithAnError_thenTheFieldIsUpdatedOnce() {
        // given
        startErrorsPage();

        // when
        save("saveAndSend", "");

        // then
        assertThat(count(anyFieldFeedback("name"))).isEqualTo(1);
    }

    // --- An inner input with an error of its own ---

    @Test
    void givenAnAmountOfLots_whenSaved_thenTheAmountIsRenderedAgainWithItsInnerInputInvalid() {
        // given: only a render marks the inner input invalid, not the amount as a whole
        startErrorsPage();

        // when
        saveAmount("lots");

        // then
        tester.assertComponentOnAjaxResponse("form:amount");
        assertThat(tester.getTagByWicketId("number").getAttribute("aria-invalid")).isEqualTo("true");
    }

    @Test
    void givenTheInnerInputShownInvalid_whenSavedWithAValidAmount_thenTheAmountIsRenderedAgainValid() {
        // given
        startErrorsPage();
        saveAmount("lots");

        // when
        saveAmount("5");

        // then
        tester.assertComponentOnAjaxResponse("form:amount");
        assertThat(tester.getTagByWicketId("number").getAttribute("aria-invalid")).isEqualTo("false");
    }

    @Test
    void givenTheInnerInputShownValidAgain_whenSavedWithAnotherValidAmount_thenNothingIsRenderedAgain() {
        // given
        startErrorsPage();
        saveAmount("lots");
        saveAmount("5");

        // when
        saveAmount("6");

        // then
        assertThat(response()).doesNotContain("<component");
    }

    private MarkupIds ids;

    private ErrorsPage startErrorsPage() {
        ErrorsPage page = tester.startPage(new ErrorsPage());
        ids = new MarkupIds(tester);
        return page;
    }

    /** Types the name and clicks the button. */
    private void save(String button, String name) {
        tester.newFormTester("form").setValue("name:input", name);
        tester.executeAjaxEvent("form:" + button, "click");
    }

    /** Types the amount, with a valid name, and clicks save. */
    private void saveAmount(String amount) {
        FormTester form = tester.newFormTester("form");
        form.setValue("name:input", "Ada");
        form.setValue("amount:input:number", amount);
        tester.executeAjaxEvent("form:save", "click");
    }

    /** Types the code and leaves the field. */
    private void leaveCode(String code) {
        tester.newFormTester("form").setValue("code:input", code);
        tester.executeAjaxEvent("form:code:input", "blur");
    }

    private String response() {
        return tester.getLastResponseAsString();
    }

    private String feedbackOf(String field) {
        return tester.getTagByWicketId(field).getChild("wicket:id", "feedback").getValue();
    }

    /** The script updating the field's feedback slot with the text, marking it invalid or not. */
    private String fieldFeedback(String field, String text, boolean invalid) {
        return anyFieldFeedback(field) + ",\"" + ids.feedback(field) + "\",\"" + text + "\"," + invalid + ")";
    }

    private String anyFieldFeedback(String field) {
        return "WicketOat.fieldFeedback(\"" + ids.field(field) + "\"";
    }

    private int count(String text) {
        return response().split(Pattern.quote(text), -1).length - 1;
    }

    /** The markup ids of the fields, their inputs and feedback slots, as the page rendered them. */
    private record MarkupIds(String html) {

        MarkupIds(WicketTester tester) {
            this(tester.getLastResponseAsString());
        }

        String field(String field) {
            return TagTester.createTagByAttribute(html, "wicket:id", field).getAttribute("id");
        }

        String input(String field) {
            return TagTester.createTagByAttribute(html, "wicket:id", field).getChild("wicket:id", "input").getAttribute("id");
        }

        String feedback(String field) {
            return TagTester.createTagByAttribute(html, "wicket:id", field).getChild("wicket:id", "feedback").getAttribute("id");
        }
    }

    /** An amount typed into an inner input, which reports its own conversion error. */
    static class AmountInput extends FormComponentPanel<Integer> implements IMarkupResourceStreamProvider {

        private final TextField<Integer> number = new TextField<>("number", new Model<>(), Integer.class);

        AmountInput(String id, IModel<Integer> model) {
            super(id, model);
            add(number);
        }

        @Override
        public void convertInput() {
            setConvertedInput(number.getConvertedInput());
        }

        @Override
        public IResourceStream getMarkupResourceStream(MarkupContainer container, Class<?> containerClass) {
            return new StringResourceStream("<wicket:panel><input wicket:id='number'/></wicket:panel>");
        }
    }

    /** The page described above. */
    public static class ErrorsPage extends WebPage implements IMarkupResourceStreamProvider {

        public final OatTextField<String> name;
        public final OatTextField<String> code;
        public final OatCustomField<Integer> amount;
        public final Form<Void> form;

        public ErrorsPage() {
            form = new Form<>("form");
            form.setOutputMarkupId(true);
            add(form);
            form.add(name = new OatTextField<String>("name", "Name", Model.of("")).setRequired(true));
            form.add(code = new OatTextField<String>("code", Model.of("Code"), Model.of(""), Model.of("Three letters"))
                    .addValidator(StringValidator.exactLength(3))
                    .add(new AjaxFormComponentUpdatingBehavior("blur") {
                        @Override
                        protected void onUpdate(AjaxRequestTarget target) {
                        }
                    }));
            form.add(amount = new OatCustomField<>("amount", "Amount", new Model<>(), AmountInput::new));
            form.add(OatSubmitButton.onSubmit("save", Model.of("Save"), target -> {
            }));
            form.add(OatSubmitButton.onSubmit("saveAndAdd", "Save", target -> target.add(form), target -> target.add(form)));
            form.add(OatSubmitButton.onSubmit("saveAndSend", "Save", target -> {
            }, target -> send(this, Broadcast.BREADTH, target)));
            form.add(new AjaxButton("cancel") {
            }.setDefaultFormProcessing(false));
            add(new AjaxLink<Void>("elsewhere") {
                @Override
                public void onClick(AjaxRequestTarget target) {
                }
            });
        }

        @Override
        public IResourceStream getMarkupResourceStream(MarkupContainer container, Class<?> containerClass) {
            return new StringResourceStream("<html><body>"
                    + "<form wicket:id='form'><div wicket:id='name'></div><div wicket:id='code'></div><div wicket:id='amount'></div>"
                    + "<button wicket:id='save'></button><button wicket:id='saveAndAdd'></button>"
                    + "<button wicket:id='saveAndSend'></button><button wicket:id='cancel'></button></form>"
                    + "<a wicket:id='elsewhere'>elsewhere</a>"
                    + "</body></html>");
        }
    }

    /** A required file upload, a button whose handler adds nothing, and a link outside the form. */
    public static class UploadPage extends WebPage implements IMarkupResourceStreamProvider {

        public final OatFileUpload files;

        public UploadPage() {
            Form<Void> form = new Form<>("form");
            add(form);
            form.add(files = new OatFileUpload("files", "Files", new ListModel<>()).setRequired(true));
            form.add(OatSubmitButton.onSubmit("save", Model.of("Save"), target -> {
            }));
            add(new AjaxLink<Void>("elsewhere") {
                @Override
                public void onClick(AjaxRequestTarget target) {
                }
            });
        }

        @Override
        public IResourceStream getMarkupResourceStream(MarkupContainer container, Class<?> containerClass) {
            return new StringResourceStream("<html><body><form wicket:id='form'><div wicket:id='files'></div>"
                    + "<button wicket:id='save'></button></form><a wicket:id='elsewhere'>elsewhere</a></body></html>");
        }
    }
}
