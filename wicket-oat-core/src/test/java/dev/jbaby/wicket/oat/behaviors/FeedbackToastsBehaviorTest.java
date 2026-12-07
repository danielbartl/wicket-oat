package dev.jbaby.wicket.oat.behaviors;

import dev.jbaby.wicket.oat.components.FeedbackPages.FeedbackPage;
import dev.jbaby.wicket.oat.components.FeedbackPages.FencePage;
import dev.jbaby.wicket.oat.components.FeedbackPages.PageFencePage;
import org.apache.wicket.util.tester.FormTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Feedback toasts: the page's messages as Oat toasts, on a full page render and after each Ajax request, without
 * adding anything to the Ajax target. The most severe message shows last, so it is in front of Oat's stack. Errors
 * that fields show inline, and messages a panel of their own (a fence) shows, are left out.
 */
class FeedbackToastsBehaviorTest {

    private final WicketTester tester = new WicketTester();

    @Test
    void givenAnInfoAndAnError_whenThePageRenders_thenEachShowsAsAToastWithItsLevelsVariant() {
        // given
        FeedbackPage page = new FeedbackPage(true);
        page.info("Info message");
        page.error("Error message");

        // when
        tester.startPage(page);

        // then
        assertThat(tester.getLastResponseAsString())
                .contains("ot.toast(\"Info message\", null, {})")
                .contains("ot.toast(\"Error message\", null, {variant: \"danger\"})");
    }

    @Test
    void givenMessagesOfMixedLevels_whenThePageRenders_thenTheMostSevereShowLastInFrontOfOatsStack() {
        // given
        FeedbackPage page = new FeedbackPage(true);
        page.error("First error");
        page.success("Saved.");
        page.info("Info message");
        page.error("Second error");

        // when
        tester.startPage(page);

        // then
        assertThat(toasts()).containsExactly("Info message", "Saved.", "First error", "Second error");
    }

    @Test
    void givenAnAjaxRequestReportingAMessageOfEachLevel_whenItRuns_thenTheyShowByLevelTheMostSevereLast() {
        // given
        tester.startPage(new FeedbackPage(true));

        // when
        tester.clickLink("several");

        // then
        assertThat(toasts()).containsExactly("Noted.", "Careful.", "Failed.", "Fatal.");
    }

    @Test
    void givenASessionMessage_whenThePageRenders_thenItShowsAsAToast() {
        // given
        tester.getSession().success("Welcome back.");

        // when
        tester.startPage(new FeedbackPage(true));

        // then
        assertThat(tester.getLastResponseAsString()).contains("ot.toast(\"Welcome back.\", null, {variant: \"success\"})");
    }

    @Test
    void givenAnAjaxRequestReportingAMessageButAddingNothing_whenItRuns_thenTheMessageShowsOnceAsAToast() {
        // given
        tester.startPage(new FeedbackPage(true));

        // when
        tester.clickLink("success");

        // then
        assertThat(count("ot.toast(\"Saved.\"")).isEqualTo(1);
        assertThat(tester.getLastResponseAsString()).contains("{variant: \"success\"}");
    }

    @Test
    void givenAToastShown_whenTheNextAjaxRequestReportsNothing_thenNoToastShows() {
        // given
        tester.startPage(new FeedbackPage(true));
        tester.clickLink("success");

        // when
        tester.clickLink("nothing");

        // then
        assertThat(tester.getLastResponseAsString()).doesNotContain("ot.toast");
    }

    @Test
    void givenAnEmptyRequiredField_whenTheFormIsSubmittedOverAjax_thenTheFormsErrorIsAToastButTheFieldsIsNot() {
        // given
        tester.startPage(new FeedbackPage(true));
        tester.newFormTester("form").setValue("name:input", "");

        // when
        tester.executeAjaxEvent("form:submit", "click");

        // then
        assertThat(tester.getLastResponseAsString())
                .contains("ot.toast(\"Please fix the errors.\", null, {variant: \"danger\"})")
                .doesNotContain("ot.toast(\"'Name' is required.\"");
    }

    @Test
    void givenAFormWithAPanelOfItsOwn_whenSubmittedOverAjaxWithAnError_thenTheMessageShowsThereAndNotAsAToast() {
        // given
        tester.startPage(new FencePage(true));
        tester.newFormTester("form").setValue("name:input", "");

        // when
        tester.executeAjaxEvent("form:ajax", "click");

        // then
        assertThat(count("Please fix the errors.")).isEqualTo(1);
        assertThat(toasts()).isEmpty();
    }

    @Test
    void givenAFormWithAPanelOfItsOwn_whenSubmittedWithAnError_thenTheMessageShowsThereAndNotAsAToast() {
        // given
        tester.startPage(new FencePage(true));
        FormTester form = tester.newFormTester("form");
        form.setValue("name:input", "");

        // when
        form.submit("plain");

        // then
        assertThat(count("Please fix the errors.")).isEqualTo(1);
        assertThat(toasts()).isEmpty();
    }

    @Test
    void givenAFormWithAPanelOfItsOwn_whenAMessageIsReportedOutsideTheForm_thenItShowsAsAToast() {
        // given
        tester.startPage(new FencePage(true));

        // when
        tester.clickLink("outside");

        // then
        assertThat(toasts()).containsExactly("Saved.");
    }

    @Test
    void givenAFormWhosePanelWasRemoved_whenSubmittedOverAjaxWithAnError_thenTheMessageShowsAsAToast() {
        // given
        FencePage page = tester.startPage(new FencePage(true));
        page.form.get("formFeedback").remove();
        tester.newFormTester("form").setValue("name:input", "");

        // when
        tester.executeAjaxEvent("form:ajax", "click");

        // then
        assertThat(toasts()).containsExactly("Please fix the errors.");
    }

    @Test
    void givenAPanelFencingTheWholePage_whenAnAjaxRequestReportsAPageAndASessionMessage_thenOnlyTheSessionsShowsAsAToast() {
        // given
        tester.startPage(new PageFencePage());

        // when
        tester.clickLink("save");

        // then
        assertThat(toasts()).containsExactly("Welcome back.");
    }

    private List<String> toasts() {
        return Pattern.compile("ot\\.toast\\(\"([^\"]*)\"").matcher(tester.getLastResponseAsString())
                .results().map(match -> match.group(1)).toList();
    }

    private int count(String text) {
        return tester.getLastResponseAsString().split(Pattern.quote(text), -1).length - 1;
    }
}
