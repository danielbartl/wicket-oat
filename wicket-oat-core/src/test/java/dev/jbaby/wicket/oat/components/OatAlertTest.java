package dev.jbaby.wicket.oat.components;

import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** OatAlert: a message in Oat's alert style, announced to screen readers. */
class OatAlertTest {

    private final WicketTester tester = new WicketTester();

    @Test
    void givenAMessage_whenRendered_thenItIsAnAlertShowingTheMessage() {
        // given
        OatAlert alert = new OatAlert("alert", "Test Message");

        // when
        tester.startComponentInPage(alert);

        // then
        assertThat(tester.getTagByWicketId("alert").getValue()).isEqualTo("Test Message");
        assertThat(tester.getTagByWicketId("alert").getAttribute("role")).isEqualTo("alert");
    }

    @Test
    void givenAMessageWithMarkup_whenRendered_thenTheMarkupIsEscaped() {
        // given: messages can come from user input, so only an explicit opt-in renders markup
        OatAlert alert = new OatAlert("alert", "<strong>Html</strong>");

        // when
        tester.startComponentInPage(alert);

        // then
        assertThat(tester.getLastResponseAsString())
                .doesNotContain("<strong>Html</strong>")
                .contains("&lt;strong&gt;Html&lt;/strong&gt;");
    }

    @Test
    void givenAMessageWithMarkupAndEscapingTurnedOff_whenRendered_thenTheMarkupIsKept() {
        // given
        OatAlert alert = new OatAlert("alert", "<strong>Html</strong>");
        alert.setEscapeModelStrings(false);

        // when
        tester.startComponentInPage(alert);

        // then
        assertThat(tester.getLastResponseAsString()).contains("<strong>Html</strong>");
    }
}
