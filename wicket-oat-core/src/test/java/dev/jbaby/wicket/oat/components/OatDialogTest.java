package dev.jbaby.wicket.oat.components;

import dev.jbaby.wicket.oat.OatVariant;
import dev.jbaby.wicket.oat.components.form.OatTextField;
import org.apache.wicket.MarkupContainer;
import org.apache.wicket.ajax.AjaxRequestTarget;
import org.apache.wicket.ajax.markup.html.AjaxLink;
import org.apache.wicket.feedback.DefaultCleanupFeedbackMessageFilter;
import org.apache.wicket.markup.IMarkupResourceStreamProvider;
import org.apache.wicket.markup.html.WebPage;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.form.Form;
import org.apache.wicket.markup.html.panel.Fragment;
import org.apache.wicket.model.Model;
import org.apache.wicket.util.resource.IResourceStream;
import org.apache.wicket.util.resource.StringResourceStream;
import org.apache.wicket.util.tester.FormTester;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.danekja.java.util.function.serializable.SerializableConsumer;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

/**
 * OatDialog: a modal dialog with a form, opened from a trigger button or by the server. Confirm submits the form
 * over Ajax and closes the dialog when the input is valid; Cancel, Escape or a click on the backdrop close it.
 */
class OatDialogTest {

    private final WicketTester tester = new WicketTester();

    // --- How it renders ---

    @Test
    void givenATriggerLabelAndATitle_whenRendered_thenTheTriggerOpensTheDialogWhichTheUserCanCloseAnyWay() {
        // given
        OatDialog dialog = new OatDialog("dialog", Model.of("Open dialog"), Model.of("Title"));

        // when
        tester.startComponentInPage(dialog);

        // then
        TagTester dialogTag = dialogTag();
        assertThat(dialogTag.getAttribute("closedby")).isEqualTo("any");
        assertThat(tester.getTagByWicketId("trigger").getAttribute("commandfor")).isEqualTo(dialogTag.getAttribute("id"));
        assertThat(tester.getTagByWicketId("header").getValue()).isEqualTo("Title");
    }

    @Test
    void givenADialog_whenRendered_thenCancelClosesItInTheBrowserAndConfirmSubmitsItsFormToTheServer() {
        // given
        OatDialog dialog = new OatDialog("dialog", Model.of("Open dialog"), Model.of("Title"));

        // when
        tester.startComponentInPage(dialog);

        // then
        TagTester cancel = tester.getTagByWicketId("cancel");
        assertThat(cancel.getAttribute("commandfor")).isEqualTo(dialogTag().getAttribute("id"));
        assertThat(cancel.getAttribute("command")).isEqualTo("close");
        TagTester confirm = tester.getTagByWicketId("confirm");
        assertThat(confirm.getAttribute("type")).isEqualTo("submit");
        assertThat(confirm.getAttribute("command")).isNull();
    }

    @Test
    void givenATriggerLabelAndATitleAsText_whenRendered_thenTheTriggerAndTheHeaderShowThem() {
        // given
        OatDialog dialog = new OatDialog("dialog", "Open dialog", "Title");

        // when
        tester.startComponentInPage(dialog);

        // then
        assertThat(tester.getTagByWicketId("triggerLabel").getValue()).isEqualTo("Open dialog");
        assertThat(tester.getTagByWicketId("header").getValue()).isEqualTo("Title");
    }

    @Test
    void givenATriggerLabelAndATitleAsModels_whenRendered_thenTheTriggerAndTheHeaderShowThem() {
        // given
        OatDialog dialog = new OatDialog("dialog", Model.of("Open dialog"), Model.of("Title"));

        // when
        tester.startComponentInPage(dialog);

        // then
        assertThat(tester.getTagByWicketId("triggerLabel").getValue()).isEqualTo("Open dialog");
        assertThat(tester.getTagByWicketId("header").getValue()).isEqualTo("Title");
    }

    @Test
    void givenADialogWithoutATriggerLabel_whenRendered_thenItsFormIsADirectChildOfTheDialogAndThereIsNoTrigger() {
        // given
        EditDialogPage page = new EditDialogPage(false);

        // when
        tester.startPage(page);

        // then
        TagTester form = dialogTag().getChild("form");
        assertThat(form).isNotNull();
        assertThat(form.getAttribute("class")).isEqualTo("oat-dialog-form");
        assertThat(tester.getLastResponseAsString()).doesNotContain("command=\"show-modal\"");
    }

    @Test
    void givenADialog_whenRendered_thenThePanelRendersADivWithAnIdSoAnAjaxRequestCanUpdateIt() {
        // given
        EditDialogPage page = new EditDialogPage(false);

        // when
        tester.startPage(page);

        // then
        TagTester panel = tester.getTagByWicketId("dialog");
        assertThat(panel.getName()).isEqualTo("div");
        assertThat(panel.getAttribute("class")).isEqualTo("oat-dialog");
        assertThat(panel.getAttribute("id")).isNotBlank();
    }

    @Test
    void givenNoButtonLabels_whenRendered_thenCancelAndConfirmAreLabelledFromTheResources() {
        // given
        OatDialog dialog = new OatDialog("dialog", "Delete item");

        // when
        tester.startComponentInPage(dialog);

        // then
        assertThat(tester.getTagByWicketId("cancelLabel").getValue()).isEqualTo("Cancel");
        assertThat(tester.getTagByWicketId("confirmLabel").getValue()).isEqualTo("Confirm");
    }

    @Test
    void givenButtonLabelsAndAConfirmVariant_whenRendered_thenTheButtonsShowThem() {
        // given
        OatDialog dialog = new OatDialog("dialog", "Delete item")
                .setCancelLabel(Model.of("Keep it"))
                .setConfirmLabel(Model.of("Delete"))
                .setConfirmVariant(OatVariant.DANGER);

        // when
        tester.startComponentInPage(dialog);

        // then
        assertThat(tester.getTagByWicketId("cancelLabel").getValue()).isEqualTo("Keep it");
        assertThat(tester.getTagByWicketId("confirmLabel").getValue()).isEqualTo("Delete");
        assertThat(tester.getTagByWicketId("confirm").getAttribute("data-variant")).isEqualTo("danger");
    }

    @Test
    void givenContentWithAnotherIdThanContentId_whenSet_thenItIsRejectedPointingToContentId() {
        // given
        OatDialog dialog = new OatDialog("dialog", "Title");

        // when
        Throwable thrown = catchThrowable(() -> dialog.setContent(new Label("body", "Hi")));

        // then
        assertThat(thrown).isInstanceOf(IllegalArgumentException.class).hasMessageContaining("OatDialog.CONTENT_ID");
    }

    @Test
    void givenNoTriggerLabel_whenRendered_thenThereIsNoTrigger() {
        // given
        OatDialog dialog = new OatDialog("dialog", (String) null, "Details");

        // when
        tester.startComponentInPage(dialog);

        // then
        assertThat(TagTester.createTagByAttribute(tester.getLastResponseAsString(), "wicket:id", "trigger")).isNull();
    }

    @Test
    void givenADialog_whenRendered_thenItHasNoXInItsCorner() {
        // given
        OatDialog dialog = new OatDialog("dialog", "Delete").setContent(new Label(OatDialog.CONTENT_ID, "Sure?"));

        // when
        tester.startComponentInPage(dialog);

        // then
        assertThat(TagTester.createTagByAttribute(tester.getLastResponseAsString(), "wicket:id", "close")).isNull();
    }

    @Test
    void givenADialogAskedForAnX_whenRendered_thenItHasOneButIsNoDrawer() {
        // given
        OatDialog dialog = new OatDialog("dialog", "Delete").setContent(new Label(OatDialog.CONTENT_ID, "Sure?"));
        dialog.setCloseButton(true);

        // when
        tester.startComponentInPage(dialog);

        // then
        assertThat(tester.getTagByWicketId("close")).isNotNull();
        assertThat(dialogTag().getAttribute("class")).isNull();
    }

    // --- Opening ---

    @Test
    void givenAClosedDialogWhoseModelChanged_whenTheServerOpensIt_thenItShowsWithItsContentRenderedAnew() {
        // given
        EditDialogPage page = tester.startPage(new EditDialogPage(false));
        page.name.setObject("Grace");

        // when
        tester.clickLink("open");

        // then
        assertThat(page.dialog.isOpen()).isTrue();
        assertThat(tester.getLastResponseAsString()).contains("value=\"Grace\"").contains("WicketOat.showDialog(");
    }

    @Test
    void givenATriggerButton_whenClicked_thenTheServerKnowsTheDialogIsOpen() {
        // given
        OatDialog dialog = new OatDialog("dialog", "Open", "Title");
        tester.startComponentInPage(dialog);

        // when
        tester.executeAjaxEvent("dialog:trigger", "click");

        // then
        assertThat(dialog.isOpen()).isTrue();
    }

    @Test
    void givenAnOpenDialog_whenClosedAndOpenedAgainInOneRequest_thenItStaysOpen() {
        // given
        EditDialogPage page = tester.startPage(new EditDialogPage(false));
        tester.clickLink("open");

        // when
        tester.clickLink("closeAndOpen");

        // then
        assertThat(page.events).containsExactly("closed");
        assertThat(page.dialog.isOpen()).isTrue();
        assertThat(tester.getLastResponseAsString()).contains("WicketOat.showDialog(").doesNotContain(".close()");
    }

    @Test
    void givenAClosedDialog_whenAnAjaxRequestRendersItAgain_thenItStaysClosed() {
        // given
        tester.startPage(new EditDialogPage(false));

        // when
        tester.clickLink("refresh");

        // then
        assertThat(tester.getTagByWicketId("dialog")).as("the dialog, rendered again").isNotNull();
        assertThat(tester.getLastResponseAsString()).doesNotContain("WicketOat.showDialog(");
    }

    @Test
    void givenAnOpenDialog_whenAnAjaxRequestRendersItAgain_thenItShowsAgain() {
        // given
        tester.startPage(new EditDialogPage(false));
        tester.clickLink("open");

        // when
        tester.clickLink("refresh");

        // then
        assertThat(tester.getLastResponseAsString()).contains("WicketOat.showDialog(");
    }

    @Test
    void givenAClosedDialog_whenOpened_thenItSlidesInRatherThanShowingAtOnce() {
        // given
        tester.startPage(new EditDialogPage(false));

        // when
        tester.clickLink("open");

        // then
        assertThat(dialogTag().getAttribute("data-oat-instant")).isNull();
    }

    @Test
    void givenAnOpenDialog_whenAnAjaxRequestRendersItAgain_thenItShowsAtOnceWithoutSlidingInAgain() {
        // given
        tester.startPage(new EditDialogPage(false));
        tester.clickLink("open");

        // when
        tester.clickLink("refresh");

        // then
        assertThat(dialogTag().hasAttribute("data-oat-instant")).isTrue();
    }

    @Test
    void givenAnOpenDialog_whenOpenedAgain_thenItShowsAtOnceWithoutSlidingInAgain() {
        // given
        tester.startPage(new EditDialogPage(false));
        tester.clickLink("open");
        tester.clickLink("refresh");

        // when
        tester.clickLink("open");

        // then
        assertThat(dialogTag().hasAttribute("data-oat-instant")).isTrue();
    }

    @Test
    void givenADialogOnAWicketContainerInDeploymentMode_whenRendered_thenTheDialogElementHasItsOwnId() {
        // given
        tester.getApplication().getMarkupSettings().setStripWicketTags(true);

        // when
        tester.startPage(ContainerPage.class);

        // then
        assertThat(tester.getLastResponseAsString()).doesNotContain("wicket:container");
        assertThat(dialogTag().getAttribute("id")).isNotBlank();
    }

    @Test
    void givenADialogOnAWicketContainerInDeploymentMode_whenTheServerOpensIt_thenTheDialogElementIsUpdatedAndShown() {
        // given
        tester.getApplication().getMarkupSettings().setStripWicketTags(true);
        tester.startPage(ContainerPage.class);
        String dialogId = dialogTag().getAttribute("id");

        // when
        tester.clickLink("open");

        // then
        assertThat(tester.getLastResponseAsString())
                .contains("<component id=\"" + dialogId + "\"")
                .contains("WicketOat.showDialog(");
    }

    // --- Closing ---

    @Test
    void givenADialog_whenRendered_thenTheBrowserReportsACloseByTheUserButNotOneByTheServerOrByARerender() {
        // given
        EditDialogPage page = new EditDialogPage(false);

        // when
        tester.startPage(page);

        // then: a close the server asked for is marked, and a replaced dialog element is checked by the element the event fired on
        assertThat(tester.getLastResponseAsString())
                .contains("data-oat-closing")
                .contains("var d=attrs.event&&attrs.event.target;if(!d||!d.isConnected)");
    }

    @Test
    void givenAnOpenDialog_whenTheUserClosesItInTheBrowser_thenTheServerKnowsItIsClosedAndOnCloseRuns() {
        // given
        EditDialogPage page = tester.startPage(new EditDialogPage(false));
        tester.clickLink("open");

        // when: Cancel, Escape or a click on the backdrop
        tester.executeAjaxEvent("dialog:dialog", "close");

        // then
        assertThat(page.dialog.isOpen()).isFalse();
        assertThat(page.events).containsExactly("closed");
    }

    @Test
    void givenADialog_whenRendered_thenTheBrowserTellsTheServerOnlyOnceTheDialogHasFadedOutAndNotIfItWasOpenedAgain() {
        // given
        EditDialogPage page = new EditDialogPage(false);

        // when
        tester.startPage(page);

        // then: after Oat's 0.3 second transition
        assertThat(tester.getLastResponseAsString()).contains("\"tr\":{").contains("\"d\":300").contains("return !d.open;");
    }

    @Test
    void givenAClosedDialog_whenTheServerClosesIt_thenOnCloseDoesNotRun() {
        // given
        EditDialogPage page = tester.startPage(new EditDialogPage(false));

        // when
        tester.clickLink("close");

        // then
        assertThat(page.events).isEmpty();
    }

    @Test
    void givenAnOpenDialog_whenTheServerClosesItTwice_thenOnCloseRunsOnceAndTheBrowserClosesItWithoutReportingBack() {
        // given
        EditDialogPage page = tester.startPage(new EditDialogPage(false));
        tester.clickLink("open");
        tester.clickLink("close");

        // when
        tester.clickLink("close");

        // then
        assertThat(page.events).containsExactly("closed");
        assertThat(page.dialog.isOpen()).isFalse();
        assertThat(tester.getLastResponseAsString()).contains("setAttribute('data-oat-closing','')").contains(".close()");
    }

    @Test
    void givenADialogOpenedWithContentForThisOnce_whenTheUserClosesIt_thenItsFormIsRenderedAgainWithoutThatContent() {
        // given
        tester.startPage(new EditDialogPage(false));
        tester.clickLink("openOnce");
        assertThat(tester.getTagByWicketId("content").getValue()).isEqualTo("Just this once");

        // when
        tester.executeAjaxEvent("dialog:dialog", "close");

        // then
        assertThat(tester.getTagByWicketId("form")).as("the dialog's form, rendered again").isNotNull();
        assertThat(tester.getLastResponseAsString()).doesNotContain("Just this once");
    }

    @Test
    void givenADialogOpenedWithContentForThisOnce_whenTheServerClosesIt_thenTheContentStaysInSightAsItFadesOut() {
        // given
        tester.startPage(new EditDialogPage(false));
        String formId = dialogTag().getChild("form").getAttribute("id");
        tester.clickLink("openOnce");

        // when
        tester.clickLink("close");

        // then
        assertThat(tester.getLastResponseAsString()).doesNotContain("<component id=\"" + formId + "\"");
    }

    @Test
    void givenADialogOnceOpenedWithContentForThisOnceAndClosedByTheServer_whenOpenedAgain_thenThatContentIsGone() {
        // given
        tester.startPage(new EditDialogPage(false));
        tester.clickLink("openOnce");
        tester.clickLink("close");

        // when
        tester.clickLink("open");

        // then
        assertThat(tester.getLastResponseAsString()).doesNotContain("Just this once");
    }

    @Test
    void givenAFailedConfirm_whenTheUserClosesTheDialog_thenItsFieldsShowTheirModelsAgainWithoutTheErrors() {
        // given: as in production, where Wicket removes the messages it showed
        tester.getApplication().getApplicationSettings().setFeedbackMessageCleanupFilter(new DefaultCleanupFeedbackMessageFilter());
        tester.startPage(new EditDialogPage(false));
        tester.clickLink("open");
        tester.newFormTester("dialog:dialog:form").setValue("content:name:input", "");
        tester.executeAjaxEvent("dialog:dialog:form:confirm", "click");

        // when
        tester.executeAjaxEvent("dialog:dialog", "close");

        // then
        assertThat(tester.getLastResponseAsString()).contains("value=\"Ada\"").doesNotContain("is required");
    }

    // --- Confirming ---

    @Test
    void givenValidInput_whenConfirmed_thenOnConfirmRunsTheModelIsUpdatedAndTheDialogCloses() {
        // given
        EditDialogPage page = tester.startPage(new EditDialogPage(false));
        tester.newFormTester("dialog:dialog:form").setValue("content:name:input", "Grace");

        // when
        tester.executeAjaxEvent("dialog:dialog:form:confirm", "click");

        // then
        assertThat(page.events).containsExactly("confirmed", "closed");
        assertThat(page.dialog.isOpen()).isFalse();
        assertThat(page.name.getObject()).isEqualTo("Grace");
        assertThat(tester.getLastResponseAsString()).contains(".close()");
    }

    @Test
    void givenOnConfirmOpensTheDialogAgain_whenConfirmed_thenItStaysOpen() {
        // given
        EditDialogPage page = tester.startPage(new EditDialogPage(false));
        page.reopenOnConfirm = true;
        tester.clickLink("open");

        // when
        tester.executeAjaxEvent("dialog:dialog:form:confirm", "click");

        // then
        assertThat(page.events).containsExactly("confirmed");
        assertThat(page.dialog.isOpen()).isTrue();
        assertThat(tester.getLastResponseAsString()).contains("WicketOat.showDialog(").doesNotContain(".close()");
    }

    @Test
    void givenInvalidInput_whenConfirmed_thenTheDialogStaysOpenShowingTheErrorsAndOnConfirmDoesNotRun() {
        // given
        EditDialogPage page = tester.startPage(new EditDialogPage(false));
        tester.newFormTester("dialog:dialog:form").setValue("content:name:input", "");

        // when
        tester.executeAjaxEvent("dialog:dialog:form:confirm", "click");

        // then
        assertThat(page.events).isEmpty();
        assertThat(tester.getLastResponseAsString())
                .doesNotContain(".close()")
                .contains("data-field=\"error\"")
                .contains("&#039;Name&#039; is required.");
    }

    @Test
    void givenOnConfirmReportsAnError_whenConfirmed_thenTheDialogStaysOpenShowingTheError() {
        // given
        EditDialogPage page = tester.startPage(new EditDialogPage(false));
        page.rejectName = "Taken";
        tester.newFormTester("dialog:dialog:form").setValue("content:name:input", "Taken");

        // when
        tester.executeAjaxEvent("dialog:dialog:form:confirm", "click");

        // then
        assertThat(tester.getLastResponseAsString()).doesNotContain(".close()").contains("That name is taken.");
    }

    @Test
    void givenInputLeftFromAFailedConfirm_whenTheDialogIsOpened_thenItShowsTheModelsWithoutTheErrors() {
        // given
        tester.startPage(new EditDialogPage(false));
        tester.newFormTester("dialog:dialog:form").setValue("content:name:input", "");
        tester.executeAjaxEvent("dialog:dialog:form:confirm", "click");
        tester.cleanupFeedbackMessages();

        // when
        tester.clickLink("open");

        // then
        assertThat(tester.getLastResponseAsString()).contains("value=\"Ada\"").doesNotContain("is required");
    }

    @Test
    void givenItsOwnForm_whenRendered_thenConfirmIsASubmitButton() {
        // given
        EditDialogPage page = new EditDialogPage(false);

        // when
        tester.startPage(page);

        // then
        assertThat(tester.getTagByWicketId("confirm").getAttribute("type")).isEqualTo("submit");
    }

    // --- Inside another form ---

    @Test
    void givenADialogInsideAPagesForm_whenRendered_thenItsFormIsANestedFormDiv() {
        // given
        EditDialogPage page = new EditDialogPage(true);

        // when
        tester.startPage(page);

        // then
        TagTester nested = tester.getTagByWicketId("form");
        assertThat(nested.getName()).isEqualTo("div");
        assertThat(nested.getAttribute("class")).isEqualTo("oat-dialog-form");
    }

    @Test
    void givenADialogInsideAPagesForm_whenConfirmed_thenOnlyTheDialogsFormIsSubmitted() {
        // given
        EditDialogPage page = tester.startPage(new EditDialogPage(true));
        tester.newFormTester("outer:dialog:dialog:form").setValue("content:name:input", "Grace");

        // when
        tester.executeAjaxEvent("outer:dialog:dialog:form:confirm", "click");

        // then
        assertThat(page.events).containsExactly("confirmed", "closed");
        assertThat(page.name.getObject()).isEqualTo("Grace");
    }

    @Test
    void givenADialogInsideAPagesForm_whenRendered_thenConfirmIsAPlainButtonSoEnterInThePagesFormCantClickIt() {
        // given
        EditDialogPage page = new EditDialogPage(true);

        // when
        tester.startPage(page);

        // then
        assertThat(tester.getTagByWicketId("confirm").getAttribute("type")).isEqualTo("button");
    }

    @Test
    void givenAClosedDialogWithAnEmptyRequiredFieldInsideAPagesForm_whenThePagesFormIsSubmitted_thenTheDialogsFieldsAreLeftOut() {
        // given
        EditDialogPage page = tester.startPage(new EditDialogPage(true));
        FormTester outer = tester.newFormTester("outer");
        outer.setValue("dialog:dialog:form:content:name:input", "");

        // when
        outer.submit();

        // then
        assertThat(page.outerSubmitted).as("the page's form was submitted, so nothing failed validation").isEqualTo(1);
        assertThat(page.name.getObject()).isEqualTo("Ada");
    }

    private TagTester dialogTag() {
        return TagTester.createTagByName(tester.getLastResponseAsString(), "dialog");
    }

    /** An edit dialog with a required name, opened from the server, optionally inside a page's form. */
    public static class EditDialogPage extends WebPage implements IMarkupResourceStreamProvider {

        public final Model<String> name = Model.of("Ada");
        public final OatTextField<String> nameField;
        public final OatDialog dialog;
        public final List<String> events = new ArrayList<>();
        public int outerSubmitted;
        public String rejectName;
        public boolean reopenOnConfirm;
        private final boolean nested;

        public EditDialogPage(boolean nested) {
            this.nested = nested;
            MarkupContainer parent = this;
            if (nested) {
                Form<Void> outer = new Form<Void>("outer") {
                    @Override
                    protected void onSubmit() {
                        outerSubmitted++;
                    }
                };
                add(outer);
                parent = outer;
            }

            dialog = new OatDialog("dialog", Model.of("Edit")) {
                @Override
                protected void onConfirm(AjaxRequestTarget target) {
                    if (name.getObject().equals(rejectName)) {
                        nameField.getInput().error("That name is taken.");
                        return;
                    }
                    events.add("confirmed");
                    if (reopenOnConfirm) {
                        open(target); // e.g. for the next record
                    }
                }

                @Override
                protected void onClose(AjaxRequestTarget target) {
                    events.add("closed");
                }
            };
            nameField = new OatTextField<String>("name", "Name", name).setRequired(true);
            Fragment body = new Fragment(OatDialog.CONTENT_ID, "fields", this);
            body.add(nameField);
            dialog.setContent(body);
            parent.add(dialog);

            add(link("open", target -> dialog.open(target)));
            add(link("openOnce", target -> dialog.open(new Label(OatDialog.CONTENT_ID, "Just this once"), target)));
            add(link("refresh", target -> target.add(dialog)));
            add(link("close", target -> dialog.close(target)));
            add(link("closeAndOpen", target -> {
                dialog.close(target);
                dialog.open(target); // e.g. the next record
            }));
        }

        @Override
        public IResourceStream getMarkupResourceStream(MarkupContainer container, Class<?> containerClass) {
            String dialogTag = "<div wicket:id='dialog'></div>";
            return new StringResourceStream("<html><body>"
                    + (nested ? "<form wicket:id='outer'>" + dialogTag + "</form>" : dialogTag)
                    + "<a wicket:id='open'>Edit</a><a wicket:id='openOnce'>Once</a>"
                    + "<a wicket:id='refresh'>Refresh</a><a wicket:id='close'>Close</a><a wicket:id='closeAndOpen'>Next</a>"
                    + "<wicket:fragment wicket:id='fields'><div wicket:id='name'></div></wicket:fragment>"
                    + "</body></html>");
        }
    }

    /** A dialog on a tag that deployment mode leaves out, opened from the server. */
    public static class ContainerPage extends WebPage implements IMarkupResourceStreamProvider {

        public final OatDialog dialog = new OatDialog("dialog", "Title");

        public ContainerPage() {
            add(dialog);
            add(link("open", target -> dialog.open(target)));
        }

        @Override
        public IResourceStream getMarkupResourceStream(MarkupContainer container, Class<?> containerClass) {
            return new StringResourceStream("<html><body><wicket:container wicket:id='dialog'></wicket:container>"
                    + "<a wicket:id='open'>Open</a></body></html>");
        }
    }

    private static AjaxLink<Void> link(String id, SerializableConsumer<AjaxRequestTarget> onClick) {
        return new AjaxLink<>(id) {
            @Override
            public void onClick(AjaxRequestTarget target) {
                onClick.accept(target);
            }
        };
    }
}
