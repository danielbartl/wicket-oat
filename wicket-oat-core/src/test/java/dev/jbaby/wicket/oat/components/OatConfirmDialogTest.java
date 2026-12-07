package dev.jbaby.wicket.oat.components;

import dev.jbaby.wicket.oat.Oat;
import dev.jbaby.wicket.oat.WicketOats;
import org.apache.wicket.MarkupContainer;
import org.apache.wicket.markup.IMarkupResourceStreamProvider;
import org.apache.wicket.markup.html.WebPage;
import org.apache.wicket.mock.MockApplication;
import org.apache.wicket.model.Model;
import org.apache.wicket.util.resource.IResourceStream;
import org.apache.wicket.util.resource.StringResourceStream;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** OatConfirmDialog: one dialog per page that asks a question, and runs an action if the user confirms it. */
class OatConfirmDialogTest {

    private final WicketTester tester = new WicketTester(new MockApplication() {
        @Override
        protected void init() {
            super.init();
            WicketOats.install(this);
        }
    });

    @AfterEach
    void tearDown() {
        tester.destroy();
    }

    @Test
    void givenAQuestionWithADetail_whenAsked_thenTheDialogOpensShowingThemWithADangerConfirmButton() {
        // given
        tester.startPage(ConfirmPage.class);

        // when
        tester.executeAjaxEvent("delete", "click");

        // then
        assertThat(tester.getLastResponseAsString()).contains("WicketOat.showDialog(");
        assertThat(tester.getTagByWicketId("header").getValue()).isEqualTo("Delete invoice?");
        assertThat(tester.getTagByWicketId("content").getValue()).isEqualTo("This can&#039;t be undone.");
        assertThat(confirmButton().getAttribute("data-variant")).isEqualTo("danger");
    }

    @Test
    void givenAQuestion_whenAsked_thenTheActionHasNotRunYet() {
        // given
        ConfirmPage page = tester.startPage(ConfirmPage.class);

        // when
        tester.executeAjaxEvent("delete", "click");

        // then
        assertThat(page.done).isEmpty();
    }

    @Test
    void givenAnOpenQuestion_whenConfirmed_thenTheActionRunsAndTheDialogCloses() {
        // given
        ConfirmPage page = tester.startPage(ConfirmPage.class);
        tester.executeAjaxEvent("delete", "click");

        // when
        tester.executeAjaxEvent("confirm:dialog:form:confirm", "click");

        // then
        assertThat(page.done).containsExactly("#12");
        assertThat(tester.getLastResponseAsString()).contains(".close()");
    }

    @Test
    void givenAConfirmedQuestion_whenConfirmIsSentAgain_thenTheActionDoesNotRunAgain() {
        // given
        ConfirmPage page = tester.startPage(ConfirmPage.class);
        tester.executeAjaxEvent("delete", "click");
        tester.executeAjaxEvent("confirm:dialog:form:confirm", "click");

        // when
        tester.executeAjaxEvent("confirm:dialog:form:confirm", "click");

        // then
        assertThat(page.done).containsExactly("#12");
    }

    @Test
    void givenAnOpenQuestion_whenTheUserClosesTheDialog_thenItIsClosed() {
        // given
        ConfirmPage page = tester.startPage(ConfirmPage.class);
        tester.executeAjaxEvent("delete", "click");

        // when: Cancel, Escape or a click on the backdrop
        tester.executeAjaxEvent("confirm:dialog", "close");

        // then
        assertThat(page.confirm.isOpen()).isFalse();
    }

    @Test
    void givenACancelledQuestion_whenConfirmIsSentAnyway_thenNothingRuns() {
        // given
        ConfirmPage page = tester.startPage(ConfirmPage.class);
        tester.executeAjaxEvent("delete", "click");
        tester.executeAjaxEvent("confirm:dialog", "close");

        // when
        tester.executeAjaxEvent("confirm:dialog:form:confirm", "click");

        // then
        assertThat(page.done).isEmpty();
    }

    @Test
    void givenAnOpenQuestion_whenAnotherWithoutADetailIsAsked_thenTheDialogShowsTheNewOne() {
        // given
        tester.startPage(ConfirmPage.class);
        tester.executeAjaxEvent("delete", "click");

        // when
        tester.executeAjaxEvent("archive", "click");

        // then
        assertThat(tester.getTagByWicketId("header").getValue()).isEqualTo("Archive invoice?");
        assertThat(tester.getTagByWicketId("confirmLabel").getValue()).isEqualTo("Archive");
        assertThat(tester.getTagByWicketId("content")).isNull();
    }

    @Test
    void givenAQuestionReplacedByAnother_whenConfirmed_thenOnlyTheNewOnesActionRuns() {
        // given
        ConfirmPage page = tester.startPage(ConfirmPage.class);
        tester.executeAjaxEvent("delete", "click");
        tester.executeAjaxEvent("archive", "click");

        // when
        tester.executeAjaxEvent("confirm:dialog:form:confirm", "click");

        // then
        assertThat(page.done).containsExactly("archived");
    }

    @Test
    void givenAConfirmDialog_whenRendered_thenItsConfirmButtonIgnoresClicksWhileAnAnswerIsHandled() {
        // given: so a double-click can't also answer the question the action asks next
        ConfirmPage page = new ConfirmPage();

        // when
        tester.startPage(page);

        // then
        String html = tester.getLastResponseAsString();
        int script = html.indexOf("\"c\":\"" + confirmButton().getAttribute("id") + "\"");
        assertThat(html.substring(html.lastIndexOf("Wicket.Ajax.ajax(", script), html.indexOf("});", script))).contains("attrs.oatBusy");
    }

    @Test
    void givenAnActionThatAsksAnotherQuestion_whenTheFirstIsConfirmed_thenTheDialogStaysOpenShowingTheSecond() {
        // given
        ConfirmPage page = tester.startPage(ConfirmPage.class);
        tester.executeAjaxEvent("deleteAll", "click");

        // when
        tester.executeAjaxEvent("confirm:dialog:form:confirm", "click");

        // then
        assertThat(page.confirm.isOpen()).isTrue();
        assertThat(tester.getTagByWicketId("header").getValue()).isEqualTo("Really delete all 12 invoices?");
        assertThat(tester.getLastResponseAsString()).contains("WicketOat.showDialog(").doesNotContain(".close()");
        assertThat(page.done).isEmpty();
    }

    @Test
    void givenASecondQuestionAskedByTheFirstsAction_whenConfirmed_thenItsActionRunsAndTheDialogCloses() {
        // given
        ConfirmPage page = tester.startPage(ConfirmPage.class);
        tester.executeAjaxEvent("deleteAll", "click");
        tester.executeAjaxEvent("confirm:dialog:form:confirm", "click");

        // when
        tester.executeAjaxEvent("confirm:dialog:form:confirm", "click");

        // then
        assertThat(page.done).containsExactly("all");
        assertThat(page.confirm.isOpen()).isFalse();
    }

    /** The dialog's confirm button; not by its wicket:id, which the dialog panel on the page shares. */
    private TagTester confirmButton() {
        return TagTester.createTagByAttribute(tester.getLastResponseAsString(), "type", "submit");
    }

    public static class ConfirmPage extends WebPage implements IMarkupResourceStreamProvider {

        public final List<String> done = new ArrayList<>();
        public final OatConfirmDialog confirm = new OatConfirmDialog("confirm");

        public ConfirmPage() {
            add(confirm);
            add(Oat.Components.button("delete", "Delete", target ->
                    confirm.ask(target, "Delete invoice?", "This can't be undone.", t -> done.add("#12"))));
            add(Oat.Components.button("archive", "Archive", target ->
                    confirm.setConfirmLabel(Model.of("Archive")).ask(target, "Archive invoice?", null, t -> done.add("archived"))));
            add(Oat.Components.button("deleteAll", "Delete all", target ->
                    confirm.ask(target, "Delete all invoices?", null, t ->
                            confirm.ask(t, "Really delete all 12 invoices?", null, t2 -> done.add("all")))));
        }

        @Override
        public IResourceStream getMarkupResourceStream(MarkupContainer container, Class<?> containerClass) {
            return new StringResourceStream("<html><body><div wicket:id='confirm'></div>"
                    + "<button wicket:id='delete'></button><button wicket:id='archive'></button>"
                    + "<button wicket:id='deleteAll'></button></body></html>");
        }
    }
}
