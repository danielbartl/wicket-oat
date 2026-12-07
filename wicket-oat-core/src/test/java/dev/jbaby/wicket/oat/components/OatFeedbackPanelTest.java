package dev.jbaby.wicket.oat.components;

import dev.jbaby.wicket.oat.components.FeedbackPages.FeedbackPage;
import dev.jbaby.wicket.oat.components.FeedbackPages.FencePage;
import dev.jbaby.wicket.oat.components.FeedbackPages.PageFencePage;
import org.apache.wicket.util.tester.FormTester;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * OatFeedbackPanel: the page's messages as Oat alerts. It leaves out the errors fields show inline, and the
 * messages of a component that has a panel of its own (its fence). Over Ajax it renders itself whenever it has
 * messages to show or to clear.
 */
class OatFeedbackPanelTest {

    private final WicketTester tester = new WicketTester();

    @Test
    void givenAMessageOfEachLevel_whenThePageRenders_thenEachIsAnAlertWithItsLevelsVariant() {
        // given
        FeedbackPage page = new FeedbackPage(false);
        page.info("Info message");
        page.success("Success message");
        page.warn("Warning message");
        page.error("Error message");

        // when
        tester.startPage(page);

        // then
        List<TagTester> alerts = TagTester.createTagsByAttribute(tester.getLastResponseAsString(), "role", "alert", false);
        assertThat(alerts).extracting(TagTester::getValue).containsExactly(
                "<span wicket:id=\"message\">Info message</span>",
                "<span wicket:id=\"message\">Success message</span>",
                "<span wicket:id=\"message\">Warning message</span>",
                "<span wicket:id=\"message\">Error message</span>");
        assertThat(alerts).extracting(alert -> alert.getAttribute("data-variant")).containsExactly(null, "success", "warning", "danger");
    }

    @Test
    void givenAnEmptyRequiredField_whenTheFormIsSubmittedOverAjax_thenThePanelShowsTheFormsErrorAndTheFieldItsOwnInline() {
        // given
        tester.startPage(new FeedbackPage(false));
        tester.newFormTester("form").setValue("name:input", "");

        // when
        tester.executeAjaxEvent("form:submit", "click");

        // then
        tester.assertComponentOnAjaxResponse("feedback");
        assertThat(tester.getLastResponseAsString()).contains("Please fix the errors.").contains("WicketOat.fieldFeedback(");
        assertThat(count("is required")).isEqualTo(1);
    }

    @Test
    void givenNoMessageShown_whenAnAjaxRequestReportsOne_thenThePanelIsRenderedWithIt() {
        // given
        tester.startPage(new FeedbackPage(false));

        // when
        tester.clickLink("success");

        // then
        tester.assertComponentOnAjaxResponse("feedback");
        assertThat(tester.getLastResponseAsString()).contains("Saved.");
    }

    @Test
    void givenAMessageShown_whenTheNextAjaxRequestReportsNothing_thenThePanelIsRenderedWithoutIt() {
        // given
        tester.startPage(new FeedbackPage(false));
        tester.clickLink("success");
        tester.cleanupFeedbackMessages(); // WicketTester keeps rendered messages for the test; drop them as a real request would

        // when
        tester.clickLink("nothing");

        // then
        tester.assertComponentOnAjaxResponse("feedback");
        assertThat(tester.getLastResponseAsString()).doesNotContain("Saved.");
    }

    @Test
    void givenNothingShownNorToShow_whenAnAjaxRequestRuns_thenThePanelStaysOutOfTheResponse() {
        // given
        tester.startPage(new FeedbackPage(false));
        tester.clickLink("success");
        tester.cleanupFeedbackMessages();
        tester.clickLink("nothing");
        tester.cleanupFeedbackMessages();

        // when
        tester.clickLink("nothing");

        // then
        assertThat(tester.getLastResponseAsString()).doesNotContain("id=\"feedback");
    }

    @Test
    void givenAFormWithAPanelOfItsOwn_whenSubmittedOverAjaxWithAnError_thenOnlyItsPanelShowsTheFormsMessage() {
        // given
        tester.startPage(new FencePage(false));
        tester.newFormTester("form").setValue("name:input", "");

        // when
        tester.executeAjaxEvent("form:ajax", "click");

        // then
        tester.assertComponentOnAjaxResponse("form:formFeedback");
        assertThat(count("Please fix the errors.")).isEqualTo(1);
    }

    @Test
    void givenAFormWithAPanelOfItsOwn_whenSubmittedWithAnError_thenOnlyItsPanelShowsTheFormsMessage() {
        // given
        tester.startPage(new FencePage(false));
        FormTester form = tester.newFormTester("form");
        form.setValue("name:input", "");

        // when
        form.submit("plain");

        // then
        assertThat(tester.getTagByWicketId("formFeedback").getValue()).contains("Please fix the errors.");
        assertThat(count("Please fix the errors.")).isEqualTo(1);
    }

    @Test
    void givenAPanelFencingTheWholePage_whenAnAjaxRequestReportsAMessage_thenThePanelShowsIt() {
        // given
        tester.startPage(new PageFencePage());

        // when
        tester.clickLink("save");

        // then
        tester.assertComponentOnAjaxResponse("feedback");
        assertThat(count("Saved.")).isEqualTo(1);
    }

    private int count(String text) {
        return tester.getLastResponseAsString().split(Pattern.quote(text), -1).length - 1;
    }
}
