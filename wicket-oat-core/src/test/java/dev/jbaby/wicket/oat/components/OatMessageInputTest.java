package dev.jbaby.wicket.oat.components;

import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;

/** OatMessageInput: a box to write a message in, and a button that sends it over Ajax. */
class OatMessageInputTest {

    private final WicketTester tester = new WicketTester();
    private final List<String> sent = new ArrayList<>();

    @Test
    void givenAMessageInput_whenRendered_thenTheBoxIsNamedMessage() {
        // given
        tester.getSession().setLocale(Locale.US);

        // when
        tester.startComponentInPage(reply());

        // then
        assertThat(tester.getTagByWicketId("text").getAttribute("aria-label")).isEqualTo("Message");
    }

    @Test
    void givenTextWithSpacesAround_whenSent_thenTheTrimmedTextIsSentAndTheBoxIsEmptied() {
        // given
        tester.startComponentInPage(reply());
        tester.newFormTester("reply:form").setValue("text", "  Thanks!  ");

        // when
        tester.executeAjaxEvent("reply:form:send", "click");

        // then
        assertThat(sent).containsExactly("Thanks!");
        assertThat(tester.getTagByWicketId("text").getValue()).isEmpty();
    }

    @Test
    void givenOnlySpaces_whenSent_thenNothingIsSent() {
        // given
        tester.startComponentInPage(reply());
        tester.newFormTester("reply:form").setValue("text", "   ");

        // when
        tester.executeAjaxEvent("reply:form:send", "click");

        // then
        assertThat(sent).isEmpty();
    }

    private OatMessageInput reply() {
        return new OatMessageInput("reply", (target, text) -> sent.add(text));
    }
}
